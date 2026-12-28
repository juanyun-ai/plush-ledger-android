import "@supabase/functions-js/edge-runtime.d.ts";
import { createClient, type SupabaseClient } from "@supabase/supabase-js";

const jsonHeaders = {
  "Content-Type": "application/json; charset=utf-8",
  "Cache-Control": "no-store",
};

Deno.serve(async (request: Request) => {
  if (request.method !== "POST") return json({ error: "Method not allowed" }, 405);

  const authorization = request.headers.get("Authorization") ?? "";
  const accessToken = authorization.replace(/^Bearer\s+/i, "").trim();
  if (!accessToken) return json({ error: "Unauthorized" }, 401);

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !anonKey || !serviceRoleKey) {
    return json({ error: "Server is not configured" }, 500);
  }

  const userClient = createClient(supabaseUrl, anonKey, {
    global: { headers: { Authorization: authorization } },
  });
  const {
    data: { user },
    error: userError,
  } = await userClient.auth.getUser();
  if (userError || !user) return json({ error: "Invalid session" }, 401);

  const admin = createClient(supabaseUrl, serviceRoleKey, {
    auth: { autoRefreshToken: false, persistSession: false },
  });

  // Storage objects block Auth user deletion. Remove the private avatar folder
  // first, and fail closed if Storage cannot be enumerated or cleaned.
  let avatarPaths: string[];
  try {
    avatarPaths = await listStorageObjectPaths(admin, "avatars", user.id);
  } catch (error) {
    console.error("avatar storage enumeration failed", error);
    return json({ error: "Unable to inspect avatar storage" }, 500);
  }
  for (let offset = 0; offset < avatarPaths.length; offset += 100) {
    const { error: removeError } = await admin.storage
      .from("avatars")
      .remove(avatarPaths.slice(offset, offset + 100));
    if (removeError) return json({ error: "Unable to clear avatar storage" }, 500);
  }

  // Supabase user deletion does not itself invalidate refresh sessions.
  // Revoke globally before deleting the Auth row; the short-lived access JWT
  // can only remain usable until the project's configured JWT expiry.
  const { error: signOutError } = await admin.auth.admin.signOut(accessToken, "global");
  if (signOutError) return json({ error: "Unable to revoke account sessions" }, 500);

  // All app-owned relational rows reference auth.users with ON DELETE CASCADE.
  // Keeping deletion anchored on the Auth row avoids a partially-cleared account.
  const { error: authError } = await admin.auth.admin.deleteUser(user.id);
  if (authError) return json({ error: "Unable to delete account" }, 500);

  await writeDeletionAudit(admin, user.id, serviceRoleKey, avatarPaths.length);
  return json({ success: true, deleted: true });
});

async function listStorageObjectPaths(
  admin: SupabaseClient,
  bucket: string,
  rootPrefix: string,
): Promise<string[]> {
  const storage = admin.storage.from(bucket);
  const directories = [rootPrefix];
  const paths: string[] = [];
  const seenDirectories = new Set<string>();

  while (directories.length) {
    const prefix = directories.shift()!;
    if (seenDirectories.has(prefix)) continue;
    seenDirectories.add(prefix);
    if (seenDirectories.size > 1000 || paths.length > 10_000) {
      throw new Error("Avatar storage tree exceeds safe deletion bounds");
    }

    for (let offset = 0;; offset += 100) {
      const { data, error } = await storage.list(prefix, {
        limit: 100,
        offset,
        sortBy: { column: "name", order: "asc" },
      });
      if (error) throw error;
      const entries = data ?? [];
      for (const entry of entries) {
        const path = `${prefix}/${entry.name}`;
        if (entry.id) paths.push(path);
        else directories.push(path);
      }
      if (entries.length < 100) break;
    }
  }
  return paths;
}

async function writeDeletionAudit(
  admin: SupabaseClient,
  userId: string,
  secret: string,
  avatarObjectsDeleted: number,
): Promise<void> {
  try {
    const subjectRef = await sha256(`audit:${userId}:${Deno.env.get("AUDIT_HASH_SECRET") || secret}`);
    const { error } = await admin.from("backend_audit_events").insert({
      event_type: "app.account.delete",
      actor_type: "app_user",
      subject_ref: subjectRef,
      outcome: "success",
      metadata: { avatarObjectsDeleted },
      created_at: Date.now(),
    });
    if (error) console.error("account deletion audit failed", error.message);
  } catch (error) {
    console.error("account deletion audit failed", error);
  }
}

async function sha256(value: string): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return Array.from(new Uint8Array(digest)).map((byte) => byte.toString(16).padStart(2, "0")).join("");
}

function json(payload: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(payload), { status, headers: jsonHeaders });
}
