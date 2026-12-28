import "@supabase/functions-js/edge-runtime.d.ts";
import { createClient, type SupabaseClient } from "@supabase/supabase-js";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Access-Control-Expose-Headers": "Retry-After",
};

type Json = Record<string, unknown>;

Deno.serve(async (request: Request) => {
  if (request.method === "OPTIONS") return json({ ok: true });
  if (request.method !== "POST") return json({ error: "Method not allowed" }, 405);

  const supabaseUrl = Deno.env.get("SUPABASE_URL")?.replace(/\/$/, "");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !anonKey || !serviceRoleKey) return json({ error: "反馈服务暂未配置" }, 500);

  const body = await safeJson(request);
  const content = stringValue(body.content, 500);
  if (content.length < 5) return json({ error: "留言内容至少 5 个字" }, 400);

  const token = bearerToken(request);
  const user = token && token !== anonKey ? await getUser(supabaseUrl, anonKey, token) : null;
  const contact = stringValue(body.contact, 120) || null;
  const clientInfo = body.client && typeof body.client === "object" ? body.client as Json : {};
  const now = Date.now();

  const admin = createClient(supabaseUrl, serviceRoleKey);
  const rate = await consumeRateLimit(
    admin,
    user ? "app.feedback.user" : "app.feedback.anon",
    user ? `user:${user.id}` : `ip:${clientAddress(request)}`,
    user ? 8 : 3,
    60 * 60,
    serviceRoleKey,
  ).catch((error) => {
    console.error("feedback rate limit failed", error);
    return null;
  });
  if (!rate) return json({ error: "留言服务暂时不可用，请稍后再试" }, 503);
  if (!rate.allowed) {
    return json(
      {
        ok: false,
        error: "RATE_LIMITED",
        message: "留言过于频繁，请稍后再试",
        retryAfter: rate.retryAfter,
      },
      429,
      { "Retry-After": String(rate.retryAfter) },
    );
  }
  const { error } = await admin.from("feedback").insert({
    user_id: user?.id ?? null,
    email: user?.email ?? contact,
    content,
    status: "new",
    source: user ? "app" : "app_local",
    page: stringValue(body.page, 80) || "about",
    app_version: stringValue(body.appVersion, 32) || null,
    client_info: clientInfo,
    created_at: now,
    updated_at: now,
  });
  if (error) return json({ error: "留言保存失败，请稍后再试" }, 500);
  return json({ ok: true, createdAt: now });
});

async function getUser(supabaseUrl: string, anonKey: string, token: string): Promise<{ id: string; email: string | null } | null> {
  const client = createClient(supabaseUrl, anonKey);
  const { data, error } = await client.auth.getUser(token);
  if (error || !data.user) return null;
  return { id: data.user.id, email: data.user.email ?? null };
}

function bearerToken(request: Request): string {
  const authorization = request.headers.get("Authorization") ?? "";
  return authorization.replace(/^Bearer\s+/i, "").trim();
}

async function safeJson(request: Request): Promise<Json> {
  try {
    const value = await request.json();
    return value && typeof value === "object" ? value as Json : {};
  } catch {
    return {};
  }
}

function stringValue(value: unknown, maxLength: number): string {
  return typeof value === "string" ? value.trim().slice(0, maxLength) : "";
}

async function consumeRateLimit(
  admin: SupabaseClient,
  scope: string,
  subject: string,
  maxRequests: number,
  windowSeconds: number,
  fallbackSecret: string,
): Promise<{ allowed: boolean; retryAfter: number }> {
  const secret = Deno.env.get("RATE_LIMIT_SECRET") || fallbackSecret;
  const keyHash = await sha256(`${scope}:${subject}:${secret}`);
  const { data, error } = await admin.rpc("consume_edge_rate_limit", {
    p_scope: scope,
    p_key_hash: keyHash,
    p_max_requests: maxRequests,
    p_window_seconds: windowSeconds,
  });
  if (error) throw new Error(`Unable to enforce feedback rate limit: ${error.message}`);
  const row = Array.isArray(data) ? data[0] : data;
  return {
    allowed: row?.is_allowed === true,
    retryAfter: Math.max(1, Number(row?.retry_after_seconds) || 1),
  };
}

function clientAddress(request: Request): string {
  const forwarded = request.headers.get("x-forwarded-for")?.split(",")[0]?.trim();
  return stringValue(
    request.headers.get("cf-connecting-ip")
      ?? request.headers.get("x-real-ip")
      ?? forwarded
      ?? "unknown",
    120,
  ) || "unknown";
}

async function sha256(value: string): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return Array.from(new Uint8Array(digest)).map((byte) => byte.toString(16).padStart(2, "0")).join("");
}

function json(payload: Json, status = 200, extraHeaders: Record<string, string> = {}): Response {
  return new Response(JSON.stringify(payload), {
    status,
    headers: {
      ...corsHeaders,
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      ...extraHeaders,
    },
  });
}
