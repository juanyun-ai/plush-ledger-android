const STORAGE_KEY = "rongrong-admin-settings";
const SESSION_KEY = "rongrong-admin-session";

const DEFAULT_SETTINGS = {
  supabaseUrl: "https://tjcijqvweivqgqfpoehf.supabase.co",
  supabaseAnonKey: "sb_publishable_Lqzz2ClyU3eIlHvoJa7Gsw_1UBi1HT9",
};

const state = {
  settings: loadSettings(),
  session: loadSession(),
  dashboard: null,
  activeTab: "overview",
  userSourceFilter: "all",
  sourceFilters: {
    feedback: "all",
    messages: "all",
    versions: "all",
    config: "all",
  },
  selectedDate: localDateKey(),
};

const els = {
  setupPanel: byId("setupPanel"),
  loginPanel: byId("loginPanel"),
  appPanel: byId("appPanel"),
  setupForm: byId("setupForm"),
  loginForm: byId("loginForm"),
  sessionLabel: byId("sessionLabel"),
  refreshBtn: byId("refreshBtn"),
  dateFilter: byId("dateFilter"),
  todayBtn: byId("todayBtn"),
  logoutBtn: byId("logoutBtn"),
  configBtn: byId("configBtn"),
  toast: byId("toast"),
  feedbackRows: byId("feedbackRows"),
  feedbackSearch: byId("feedbackSearch"),
  userRows: byId("userRows"),
  userSearch: byId("userSearch"),
  messageForm: byId("messageForm"),
  versionForm: byId("versionForm"),
  configForm: byId("configForm"),
  kpiGrid: byId("kpiGrid"),
  supportNotice: byId("supportNotice"),
  refreshMeta: byId("refreshMeta"),
  signupChart: byId("signupChart"),
  activeChart: byId("activeChart"),
  transactionChart: byId("transactionChart"),
  feedbackStatusChart: byId("feedbackStatusChart"),
  regionChart: byId("regionChart"),
  ageChart: byId("ageChart"),
  genderChart: byId("genderChart"),
  deviceBrandChart: byId("deviceBrandChart"),
  portraitCoverageChart: byId("portraitCoverageChart"),
  activityRows: byId("activityRows"),
  opsNotice: byId("opsNotice"),
  opsKpiGrid: byId("opsKpiGrid"),
  opsUsage: byId("opsUsage"),
  opsRelease: byId("opsRelease"),
  opsMonthly: byId("opsMonthly"),
  opsQuarterly: byId("opsQuarterly"),
  opsBucketRows: byId("opsBucketRows"),
  userModal: byId("userModal"),
  userModalSource: byId("userModalSource"),
  userModalTitle: byId("userModalTitle"),
  userModalBody: byId("userModalBody"),
  closeUserModal: byId("closeUserModal"),
};

const links = [
  ["产品官网", "https://privacy.xiaoxing.online/", "用户看到的下载与隐私入口"],
  ["管理后台", "https://admin.xiaoxing.online/", "当前后台地址"],
  ["GitHub 仓库", "https://github.com/juanyun-ai/plush-ledger-android", "Android 源码、Pages 和 Releases"],
  ["GitHub Releases", "https://github.com/juanyun-ai/plush-ledger-android/releases", "上传和检查 APK 发布包"],
  ["Supabase", "https://supabase.com/dashboard/projects", "数据库、Auth、Storage、Edge Functions"],
  ["Cloudflare Pages", "https://dash.cloudflare.com/", "官网与管理台静态托管"],
  ["火山引擎 DNS", "https://console.volcengine.com/TrafficRoute/dns/publiczone/zones?", "xiaoxing.online 域名解析"],
  ["火山对象存储", "https://console.volcengine.com/tos", "TOS 资源包、桶和文件"],
  ["火山费用中心", "https://console.volcengine.com/finance/renew/", "资源包续费与到期管理"],
  ["微信公众平台", "https://mp.weixin.qq.com/", "小程序审核、版本和隐私协议"],
  ["DeepSeek 控制台", "https://platform.deepseek.com/", "AI Key、余额和调用情况"],
  ["产品隐私政策", "https://privacy.xiaoxing.online/privacy.html", "App 内跳转的隐私政策页面"],
];

init();

function init() {
  byId("supabaseUrl").value = state.settings.supabaseUrl || "";
  byId("supabaseAnonKey").value = state.settings.supabaseAnonKey || "";
  els.dateFilter.value = state.selectedDate;
  renderLinks();
  bindEvents();
  resetMessageForm();
  resetVersionForm();
  resetConfigForm();
  renderShell();
  if (isReady()) loadDashboard();
}

function bindEvents() {
  els.setupForm.addEventListener("submit", (event) => {
    event.preventDefault();
    const supabaseUrl = normalizeSupabaseUrl(byId("supabaseUrl").value);
    const supabaseAnonKey = byId("supabaseAnonKey").value.trim();
    if (!supabaseUrl) return toast("请输入 https://xxxx.supabase.co 格式的项目 URL", true);
    if (!supabaseAnonKey) return toast("请输入 Supabase anon key", true);
    state.settings = {
      supabaseUrl,
      supabaseAnonKey,
    };
    saveJson(STORAGE_KEY, state.settings);
    toast("连接配置已保存");
    renderShell();
  });

  els.loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    await login(byId("email").value.trim(), byId("password").value);
  });

  els.refreshBtn.addEventListener("click", () => loadDashboard());
  els.dateFilter.addEventListener("change", () => {
    state.selectedDate = els.dateFilter.value || localDateKey();
    loadDashboard();
  });
  els.todayBtn.addEventListener("click", () => {
    state.selectedDate = localDateKey();
    els.dateFilter.value = state.selectedDate;
    loadDashboard();
  });
  els.logoutBtn.addEventListener("click", logout);
  els.configBtn.addEventListener("click", resetConnection);
  els.feedbackSearch.addEventListener("input", renderFeedback);
  els.userSearch.addEventListener("input", renderUsers);
  document.querySelectorAll("[data-user-source]").forEach((button) => {
    button.addEventListener("click", () => {
      state.userSourceFilter = button.dataset.userSource || "all";
      renderUsers();
    });
  });
  document.querySelectorAll("[data-source-filter]").forEach((button) => {
    button.addEventListener("click", () => {
      const group = button.dataset.sourceFilter;
      if (!group) return;
      state.sourceFilters[group] = button.dataset.sourceValue || "all";
      renderSourceFilteredGroup(group);
      syncFormTargetForGroup(group);
    });
  });

  document.querySelectorAll(".tab").forEach((button) => {
    button.addEventListener("click", () => switchTab(button.dataset.tab));
  });

  byId("resetMessageForm").addEventListener("click", resetMessageForm);
  els.messageForm.addEventListener("submit", saveMessage);
  els.versionForm.addEventListener("submit", saveVersion);
  els.configForm.addEventListener("submit", saveConfig);
  byId("messageTarget").addEventListener("change", updateMessageSourcePlaceholder);
  byId("versionPlatform").addEventListener("change", updateVersionPlatformFields);
  byId("configTarget").addEventListener("change", updateConfigKeyPlaceholder);
  els.closeUserModal.addEventListener("click", closeUserModal);
  els.userModal.addEventListener("click", (event) => {
    if (event.target === els.userModal) closeUserModal();
  });
}

function renderShell() {
  const configured = Boolean(state.settings.supabaseUrl && state.settings.supabaseAnonKey);
  const loggedIn = Boolean(state.session?.access_token);
  els.setupPanel.classList.toggle("hidden", configured);
  els.loginPanel.classList.toggle("hidden", !configured || loggedIn);
  els.appPanel.classList.toggle("hidden", !configured || !loggedIn);
  els.sessionLabel.textContent = loggedIn ? `已登录：${state.session.user?.email || "管理员"}` : "未登录";
  els.refreshBtn.disabled = !loggedIn;
  els.logoutBtn.disabled = !loggedIn;
  els.configBtn.disabled = !configured;
}

async function login(email, password) {
  const response = await fetch(`${state.settings.supabaseUrl}/auth/v1/token?grant_type=password`, {
    method: "POST",
    headers: baseHeaders(),
    body: JSON.stringify({ email, password }),
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throwToast(data.error_description || data.msg || "登录失败");
  state.session = normalizeSession(data);
  saveSession(state.session);
  toast("登录成功");
  renderShell();
  await loadDashboard();
}

async function logout() {
  const accessToken = state.session?.access_token;
  if (accessToken) {
    await fetch(`${state.settings.supabaseUrl}/auth/v1/logout`, {
      method: "POST",
      headers: {
        ...baseHeaders(),
        Authorization: `Bearer ${accessToken}`,
      },
    }).catch(() => null);
  }
  state.session = null;
  clearSession();
  state.dashboard = null;
  renderShell();
  toast("已退出");
}

function resetConnection() {
  if (!confirm("确认恢复默认 Supabase 连接并退出当前登录？")) return;
  state.settings = DEFAULT_SETTINGS;
  state.session = null;
  state.dashboard = null;
  saveJson(STORAGE_KEY, state.settings);
  clearSession();
  byId("supabaseUrl").value = state.settings.supabaseUrl;
  byId("supabaseAnonKey").value = state.settings.supabaseAnonKey;
  renderShell();
  toast("已恢复默认连接");
}

async function loadDashboard() {
  if (!isReady()) return;
  try {
    state.dashboard = await adminAction("dashboard", { date: state.selectedDate });
    state.selectedDate = state.dashboard?.analytics?.summary?.selected_date || state.selectedDate;
    els.dateFilter.value = state.selectedDate;
    renderDashboard();
    toast("数据已刷新");
  } catch (error) {
    toast(error.message || "读取失败", true);
  }
}

function renderDashboard() {
  const data = state.dashboard || {};
  const feedback = data.feedback || [];
  renderOverview();
  renderUsers();
  renderFeedback();
  renderMessages();
  renderVersions();
  renderConfig();
  renderOps();
}

function renderOverview() {
  const analytics = state.dashboard?.analytics || {};
  const summary = analytics.summary || {};
  const support = analytics.support_email || {};
  const selectedLabel = summary.selected_date || state.selectedDate || "-";
  els.refreshMeta.textContent = analytics.refreshed_at
    ? `上次刷新：${formatTime(analytics.refreshed_at)}。当前查看北京时间 ${selectedLabel} 的真实数据。`
    : "等待刷新数据。";
  els.supportNotice.innerHTML = `
    <strong>反馈来源说明</strong>
    <span>后台已同步 App feedback 和小程序 mini_feedback。${escapeHtml(support.address || "2998319435@qq.com")} 是备用收件箱；请优先引导用户使用 App/小程序内在线留言。</span>
  `;

  const cards = [
    ["App 用户", summary.app_users, `${summary.app_profiles || 0} 个已建档案`],
    ["小程序用户", summary.mini_users, "mini_users 表，不与 App 合并"],
    ["选日 App 可证活跃", summary.app_day_active_users, `打开事件 ${summary.app_day_open_events || 0} / Auth 登录 ${summary.app_day_auth_logins || 0} / 设备同步 ${summary.app_day_device_seen_users || 0}`],
    ["选日小程序可证活跃", summary.mini_day_active_users, `session 用户 ${summary.mini_day_session_users || 0}`],
    ["选日 App 记账发生", summary.app_day_records, `${summary.app_day_record_users || 0} 个用户；不是登录次数`],
    ["选日小程序记账发生", summary.mini_day_records, `${summary.mini_day_record_users || 0} 个用户`],
    ["地区已采集", summary.region_known_users, `${summary.region_unknown_users || 0} 个用户未填写`],
    ["设备已采集", summary.device_brand_known_users, `${summary.device_brand_unknown_users || 0} 个用户未同步品牌`],
    ["云端 App 账目", summary.transactions, `支出 ${formatMoney(summary.expense_minor)} / 收入 ${formatMoney(summary.income_minor)}`],
    ["新反馈", summary.feedback_new, `${summary.feedback_total || 0} 条反馈 · App ${summary.app_feedback_total || 0} / 小程序 ${summary.mini_feedback_total || 0}`],
  ];
  els.kpiGrid.innerHTML = cards.map(([label, value, desc]) => `
    <article class="kpi-card">
      <span>${escapeHtml(label)}</span>
      <strong>${escapeHtml(value ?? "-")}</strong>
      <small>${escapeHtml(desc || "")}</small>
    </article>
  `).join("");

  renderStackedBars(els.signupChart, analytics.charts?.signups_by_day || [], ["App", "小程序"]);
  renderStackedBars(els.activeChart, analytics.charts?.active_by_day || [], ["App 可证活跃", "小程序可证活跃"]);
  renderStackedBars(els.transactionChart, analytics.charts?.transactions_by_day || [], ["App", "小程序"]);
  renderStatusBars(els.feedbackStatusChart, analytics.charts?.feedback_by_status || []);
  renderHorizontalStackedBars(els.regionChart, analytics.charts?.region_distribution || [], ["App", "小程序"]);
  renderHorizontalStackedBars(els.ageChart, analytics.charts?.age_distribution || [], ["App", "小程序"]);
  renderHorizontalStackedBars(els.genderChart, analytics.charts?.gender_distribution || [], ["App", "小程序"]);
  renderHorizontalStackedBars(els.deviceBrandChart, analytics.charts?.device_brand_distribution || [], ["App", "小程序"]);
  renderHorizontalStackedBars(els.portraitCoverageChart, analytics.charts?.portrait_coverage || [], ["已采集", "未采集"]);
  renderActivity(analytics.activity || []);
}

function renderUsers() {
  const keyword = els.userSearch.value.trim().toLowerCase();
  const rows = (state.dashboard?.users || []).filter((item) => {
    const sourceKey = item.source_key || "";
    if (state.userSourceFilter !== "all" && sourceKey !== state.userSourceFilter) return false;
    const haystack = [
      item.source,
      sourceKey,
      item.user_id,
      item.display_name,
      item.email,
      item.contact,
      item.device_brand,
      item.device_model,
      item.device_platform,
      genderLabel(item.gender),
      item.gender_text,
      item.birth_date,
      item.age_bucket,
      item.province,
      item.city,
      item.region,
      item.signature,
      item.role,
    ].join(" ").toLowerCase();
    return !keyword || haystack.includes(keyword);
  });
  document.querySelectorAll("[data-user-source]").forEach((button) => {
    const active = button.dataset.userSource === state.userSourceFilter;
    button.classList.toggle("active", active);
    button.setAttribute("aria-pressed", active ? "true" : "false");
  });
  els.userRows.innerHTML = rows.map((item) => `
    <tr>
      <td><span class="source-tag">${escapeHtml(item.source || "-")}</span></td>
      <td>
        <strong>${escapeHtml(item.display_name || "-")}</strong>
        <div class="item-meta">${escapeHtml(item.account_no || shortId(item.user_id || ""))}</div>
      </td>
      <td>${escapeHtml(item.email || item.contact || "-")}</td>
      <td>
        ${escapeHtml(deviceLabel(item))}
        <div class="item-meta">${escapeHtml(item.app_version ? `v${item.app_version}` : item.device_platform || "")}</div>
      </td>
      <td>${escapeHtml(genderLabel(item.gender))}</td>
      <td>${escapeHtml(item.birth_date || "未填写")}</td>
      <td>${escapeHtml(item.region || "未填写")}</td>
      <td>${formatTime(item.registered_at)}</td>
      <td>${formatTime(item.last_login_at)}</td>
      <td>${formatBool(item.today_logged_in)}</td>
      <td>${Number(item.total_records || 0)}</td>
      <td>${Number(item.today_records || 0)}</td>
      <td>${Number(item.today_sync_records || 0)}</td>
      <td>${Number(item.feedback_count || 0)}</td>
      <td class="content-cell">${escapeHtml(item.evidence || "")}</td>
      <td><button class="small ghost" data-user-detail="${escapeHtml(item.source_key || "")}:${escapeHtml(item.user_id || "")}" type="button">查看</button></td>
    </tr>
  `).join("") || `<tr><td colspan="16">暂无用户</td></tr>`;
  document.querySelectorAll("[data-user-detail]").forEach((button) => {
    button.addEventListener("click", () => openUserModal(button.dataset.userDetail || ""));
  });
}

function renderFeedback() {
  const keyword = els.feedbackSearch.value.trim().toLowerCase();
  syncSourceFilterButtons("feedback");
  const rows = filterByModuleSource(state.dashboard?.feedback || [], "feedback").filter((item) => {
    const haystack = `${item.source_label || ""} ${item.email || ""} ${item.content || ""} ${item.status || ""} ${moduleSourceLabel(item, "feedback")}`.toLowerCase();
    return !keyword || haystack.includes(keyword);
  });
  els.feedbackRows.innerHTML = rows.map((item) => `
    <tr>
      <td>${formatTime(item.created_at)}</td>
      <td><span class="source-tag">${escapeHtml(item.source_label || "App")}</span></td>
      <td>${escapeHtml(item.email || "-")}</td>
      <td class="content-cell">${escapeHtml(item.content || "")}</td>
      <td class="reply-cell">
        <textarea data-feedback-reply="${escapeHtml(item.id)}" maxlength="500" placeholder="写给这个用户的点对点回复">${escapeHtml(item.developer_reply || "")}</textarea>
        <div class="reply-actions">
          <button class="reply-save-button" data-feedback-reply-save="${escapeHtml(item.id)}" type="button">${item.developer_reply ? "更新回复给用户" : "发送回复给用户"}</button>
          <small>${item.replied_at ? `用户打开反馈页后可见 · ${formatTime(item.replied_at)}${item.reply_seen_at ? ` · 已读 ${formatTime(item.reply_seen_at)}` : ""}` : "未回复"}</small>
        </div>
      </td>
      <td><span class="status">${statusLabel(item.status)}</span></td>
      <td>
        <select data-feedback-status="${item.id}">
          ${["new", "triaged", "done", "ignored"].map((value) => `<option value="${value}" ${item.status === value ? "selected" : ""}>${statusLabel(value)}</option>`).join("")}
        </select>
      </td>
    </tr>
  `).join("") || `<tr><td colspan="7">暂无反馈</td></tr>`;
  document.querySelectorAll("[data-feedback-status]").forEach((select) => {
    select.addEventListener("change", async () => {
      await adminAction("feedback.updateStatus", { id: select.dataset.feedbackStatus, status: select.value });
      await loadDashboard();
    });
  });
  document.querySelectorAll("[data-feedback-reply-save]").forEach((button) => {
    button.addEventListener("click", async () => {
      const id = button.dataset.feedbackReplySave;
      const textarea = document.querySelector(`[data-feedback-reply="${cssEscape(id)}"]`);
      const reply = textarea ? textarea.value.trim() : "";
      button.disabled = true;
      try {
        await adminAction("feedback.reply", { id, reply });
        toast(reply ? "回复已发送/保存，用户打开反馈页后可见" : "回复已清空");
        await loadDashboard();
      } catch (error) {
        toast(error.message || "保存失败", true);
      } finally {
        button.disabled = false;
      }
    });
  });
}

function renderMessages() {
  const list = byId("messageList");
  syncSourceFilterButtons("messages");
  const rows = filterByModuleSource(state.dashboard?.messages || [], "messages");
  list.innerHTML = rows.map((item) => `
    <article class="item">
      <div class="item-head">
        <div>
          <div class="item-title">${escapeHtml(item.title)}</div>
          <div class="item-meta">${formatTime(item.created_at)} · ${escapeHtml(item.source_key || "manual")} · ${sourceBadge(item, "messages")}</div>
        </div>
      </div>
      <p>${escapeHtml(item.body).replace(/\n/g, "<br>")}</p>
      <div class="item-actions">
        <button class="small ghost" data-edit-message="${item.id}" type="button">编辑</button>
        <button class="small ghost danger" data-delete-message="${item.id}" type="button">删除</button>
      </div>
    </article>
  `).join("") || `<p class="muted">${emptySourceText("messages")}</p>`;
  bindMessageActions();
}

function bindMessageActions() {
  document.querySelectorAll("[data-edit-message]").forEach((button) => {
    button.addEventListener("click", () => {
      const item = state.dashboard.messages.find((row) => row.id === button.dataset.editMessage);
      if (!item) return;
      byId("messageId").value = item.id;
      byId("messageTitle").value = item.title || "";
      byId("messageBody").value = item.body || "";
      byId("messageSourceKey").value = item.source_key || "";
      byId("messageTarget").value = moduleSource(item, "messages");
      updateMessageSourcePlaceholder();
      switchTab("messages");
    });
  });
  document.querySelectorAll("[data-delete-message]").forEach((button) => {
    button.addEventListener("click", async () => {
      if (!confirm("确认删除这条消息？")) return;
      await adminAction("message.delete", { id: button.dataset.deleteMessage });
      await loadDashboard();
    });
  });
}

async function saveMessage(event) {
  event.preventDefault();
  const target = byId("messageTarget").value || "mini";
  await adminAction("message.upsert", {
    id: byId("messageId").value || undefined,
    target,
    title: byId("messageTitle").value.trim(),
    body: byId("messageBody").value.trim(),
    source_key: sourceKeyForTarget(target, byId("messageSourceKey").value),
  });
  resetMessageForm();
  await loadDashboard();
}

function resetMessageForm() {
  els.messageForm.reset();
  byId("messageId").value = "";
  byId("messageTarget").value = defaultTargetForGroup("messages");
  updateMessageSourcePlaceholder();
}

function renderVersions() {
  const list = byId("versionList");
  syncSourceFilterButtons("versions");
  const rows = filterByModuleSource(state.dashboard?.versions || [], "versions");
  list.innerHTML = rows.map((item) => `
    <article class="item">
      <div class="item-head">
        <div>
          <div class="item-title">${versionPlatformLabel(item.platform)} · v${escapeHtml(item.version_name)} (${item.version_code})</div>
          <div class="item-meta">${releaseStageLabel(item.release_stage)} · ${item.active ? "启用" : "停用"} · ${item.is_mandatory ? "强制更新" : "普通更新"} · ${formatTime(item.published_at)}</div>
        </div>
      </div>
      <p>${escapeHtml(item.release_notes || "").replace(/\n/g, "<br>")}</p>
      <div class="item-actions">
        <button class="small ghost" data-edit-version="${escapeHtml(`${versionPlatformValue(item.platform)}:${item.version_code}`)}" type="button">填入表单</button>
      </div>
    </article>
  `).join("") || `<p class="muted">${emptySourceText("versions")}</p>`;
  document.querySelectorAll("[data-edit-version]").forEach((button) => {
    button.addEventListener("click", () => fillVersion(button.dataset.editVersion));
  });
}

function fillVersion(versionKey) {
  const [platform, versionCode] = String(versionKey || "").split(":");
  const item = state.dashboard.versions.find((row) =>
    versionPlatformValue(row.platform) === versionPlatformValue(platform) &&
    String(row.version_code) === String(versionCode || versionKey)
  );
  if (!item) return;
  byId("versionPlatform").value = versionPlatformValue(item.platform);
  byId("releaseStage").value = item.release_stage || "production";
  byId("versionCode").value = item.version_code || "";
  byId("versionName").value = item.version_name || "";
  byId("apkUrl").value = item.artifact_url || item.apk_url || "";
  byId("backupApkUrl").value = item.backup_artifact_url || item.backup_apk_url || "";
  byId("sha256").value = item.artifact_sha256 || item.sha256 || "";
  byId("fileSizeBytes").value = item.artifact_size_bytes || item.file_size_bytes || "";
  byId("releaseNotes").value = item.release_notes || "";
  byId("mandatory").checked = Boolean(item.is_mandatory);
  byId("active").checked = item.active !== false;
  updateVersionPlatformFields();
  switchTab("versions");
}

async function saveVersion(event) {
  event.preventDefault();
  const platform = byId("versionPlatform").value || "android";
  const fileSizeText = byId("fileSizeBytes").value.trim();
  await adminAction("version.upsert", {
    platform,
    release_stage: byId("releaseStage").value || "candidate",
    artifact_kind: artifactKindForPlatform(platform, Boolean(byId("apkUrl").value.trim())),
    version_code: Number(byId("versionCode").value),
    version_name: byId("versionName").value.trim(),
    artifact_url: byId("apkUrl").value.trim() || null,
    backup_artifact_url: byId("backupApkUrl").value.trim() || null,
    artifact_sha256: byId("sha256").value.trim() || null,
    artifact_size_bytes: fileSizeText ? Number(fileSizeText) : null,
    release_notes: byId("releaseNotes").value.trim(),
    is_mandatory: byId("mandatory").checked,
    active: byId("active").checked,
  });
  resetVersionForm();
  await loadDashboard();
}

function renderConfig() {
  const list = byId("configList");
  syncSourceFilterButtons("config");
  const rows = filterByModuleSource(state.dashboard?.config || [], "config");
  list.innerHTML = rows.map((item) => `
    <article class="item">
      <div class="item-head">
        <div>
          <div class="item-title">${escapeHtml(item.key)}</div>
          <div class="item-meta">${sourceBadge(item, "config")} · ${item.active ? "启用" : "停用"} · ${formatTime(item.updated_at)}</div>
        </div>
      </div>
      <pre>${escapeHtml(JSON.stringify(item.value, null, 2))}</pre>
      <p class="muted">${escapeHtml(item.description || "")}</p>
      <div class="item-actions">
        <button class="small ghost" data-edit-config="${item.key}" type="button">编辑</button>
        <button class="small ghost danger" data-delete-config="${item.key}" type="button">删除</button>
      </div>
    </article>
  `).join("") || `<p class="muted">${emptySourceText("config")}</p>`;
  bindConfigActions();
}

function bindConfigActions() {
  document.querySelectorAll("[data-edit-config]").forEach((button) => {
    button.addEventListener("click", () => {
      const item = state.dashboard.config.find((row) => row.key === button.dataset.editConfig);
      if (!item) return;
      byId("configKey").value = item.key;
      byId("configValue").value = JSON.stringify(item.value, null, 2);
      byId("configDescription").value = item.description || "";
      byId("configActive").checked = item.active !== false;
      byId("configTarget").value = moduleSource(item, "config");
      updateConfigKeyPlaceholder();
    });
  });
  document.querySelectorAll("[data-delete-config]").forEach((button) => {
    button.addEventListener("click", async () => {
      if (!confirm("确认删除这个配置？")) return;
      await adminAction("config.delete", { key: button.dataset.deleteConfig });
      await loadDashboard();
    });
  });
}

async function saveConfig(event) {
  event.preventDefault();
  let value;
  try {
    value = JSON.parse(byId("configValue").value);
  } catch {
    return toast("JSON 值格式不正确", true);
  }
  const target = byId("configTarget").value || "mini";
  await adminAction("config.upsert", {
    target,
    key: normalizeConfigKey(byId("configKey").value, target),
    value,
    description: byId("configDescription").value.trim(),
    active: byId("configActive").checked,
  });
  resetConfigForm();
  await loadDashboard();
}

function resetVersionForm() {
  els.versionForm.reset();
  byId("versionPlatform").value = defaultTargetForGroup("versions");
  byId("releaseStage").value = "candidate";
  byId("active").checked = true;
  updateVersionPlatformFields();
}

function resetConfigForm() {
  els.configForm.reset();
  byId("configTarget").value = defaultTargetForGroup("config");
  byId("configValue").value = "{}";
  byId("configActive").checked = true;
  updateConfigKeyPlaceholder();
}

function renderLinks() {
  byId("linksGrid").innerHTML = links.map(([title, url, desc]) => `
    <a class="link-card" href="${url}" target="_blank" rel="noreferrer">
      <strong>${escapeHtml(title)}</strong>
      <span>${escapeHtml(desc)}</span>
    </a>
  `).join("");
}

function renderOps() {
  const ops = state.dashboard?.ops || {};
  const warnings = Array.isArray(ops.warnings) ? ops.warnings : [];
  els.opsNotice.innerHTML = warnings.length
    ? `<strong>需要留意</strong><span>${warnings.map(escapeHtml).join("；")}</span>`
    : `<strong>当前健康</strong><span>核心数据容量很轻，短期不用升级 Supabase；重点是定期备份和清理发布包。</span>`;

  const cards = [
    ["数据库", bytesLabel(ops.database?.bytes), `${percentLabel(ops.database?.bytes, ops.database?.limit_bytes)} / Free 500MB`],
    ["Storage", bytesLabel(ops.storage?.total_bytes), `${percentLabel(ops.storage?.total_bytes, ops.storage?.limit_bytes)} / Free 1GB`],
    ["APK 存储桶", bytesLabel(ops.storage?.app_releases_bytes), `${Number(ops.storage?.app_releases_objects || 0)} 个对象`],
    ["最新版本", ops.release?.latest_version_name ? `v${ops.release.latest_version_name}` : "-", `${bytesLabel(ops.release?.latest_file_size_bytes)} · ${ops.release?.carrier || "未识别线路"}`],
    ["TOS 承载", ops.release?.uses_volc_tos ? "已接入" : "未承载", ops.release?.uses_volc_tos ? "可继续续小规格" : "当前主链路仍是 GitHub / Supabase"],
    ["分享卡片", ops.client_cache?.share_cards_strategy || "按需下载", `单机上限 ${bytesLabel(ops.client_cache?.share_cards_limit_bytes || 64 * 1024 * 1024)}`],
    ["安装包清理", ops.client_cache?.apk_cleanup || "安装后自动清理", "不删除账本、头像和导出文件"],
    ["备份策略", ops.backup?.status || "建议开启", ops.backup?.recommendation || "每月一次 Supabase 逻辑备份"],
  ];
  els.opsKpiGrid.innerHTML = cards.map(([label, value, desc]) => `
    <article class="kpi-card">
      <span>${escapeHtml(label)}</span>
      <strong>${escapeHtml(value ?? "-")}</strong>
      <small>${escapeHtml(desc || "")}</small>
    </article>
  `).join("");

  els.opsUsage.innerHTML = [
    usageRow("数据库", ops.database?.bytes, ops.database?.limit_bytes),
    usageRow("Storage", ops.storage?.total_bytes, ops.storage?.limit_bytes),
    usageRow("app-releases 桶", ops.storage?.app_releases_bytes, ops.storage?.limit_bytes),
  ].join("");

  const release = ops.release || {};
  els.opsRelease.innerHTML = `
    ${opsItem("APK 主线路", release.primary_url || "未配置")}
    ${opsItem("APK 备用线路", release.backup_url || "未配置")}
    ${opsItem("线路判断", release.carrier || "未识别")}
    ${opsItem("火山 TOS", release.uses_volc_tos ? "当前版本链路已出现火山 TOS" : "当前版本链路未发现火山 TOS")}
    ${opsItem("迁移建议", release.migration_note || "分享卡片继续按需缓存；APK 镜像可等 TOS 资源包续费前再接入。")}
  `;

  els.opsMonthly.innerHTML = checklist(ops.monthly || []);
  els.opsQuarterly.innerHTML = checklist(ops.quarterly || []);
  const buckets = Array.isArray(ops.storage?.buckets) ? ops.storage.buckets : [];
  els.opsBucketRows.innerHTML = buckets.map((bucket) => `
    <tr>
      <td>${escapeHtml(bucket.bucket_id || "-")}</td>
      <td>${Number(bucket.object_count || 0)}</td>
      <td>${bytesLabel(bucket.bytes)}</td>
      <td>${escapeHtml(bucketAdvice(bucket))}</td>
    </tr>
  `).join("") || `<tr><td colspan="4">暂无 Storage 分桶数据；请先部署 admin_ops_stats 数据库函数。</td></tr>`;
}

function usageRow(label, value, limit) {
  const used = Number(value || 0);
  const cap = Number(limit || 0);
  const percent = cap > 0 ? Math.min(100, used / cap * 100) : 0;
  return `
    <div class="usage-row">
      <div>
        <strong>${escapeHtml(label)}</strong>
        <span>${bytesLabel(used)} / ${bytesLabel(cap)}</span>
      </div>
      <div class="usage-meter"><i style="width:${percent}%"></i></div>
      <b>${percent.toFixed(1)}%</b>
    </div>
  `;
}

function opsItem(label, value) {
  return `<div class="ops-item"><span>${escapeHtml(label)}</span><strong>${escapeHtml(value || "-")}</strong></div>`;
}

function checklist(rows) {
  return rows.length
    ? rows.map((item) => `<div class="check-row"><span>✓</span><p>${escapeHtml(item)}</p></div>`).join("")
    : `<p class="muted">暂无清单</p>`;
}

function bucketAdvice(bucket) {
  const id = String(bucket.bucket_id || "");
  const bytes = Number(bucket.bytes || 0);
  if (id === "app-releases") return bytes > 300 * 1024 * 1024 ? "旧 APK 较多，确认无旧客户端依赖后清理。" : "保留最近稳定包即可。";
  if (id === "avatars") return "用户头像，谨慎清理。";
  return "按用途确认是否需要保留。";
}

function renderSourceFilteredGroup(group) {
  if (group === "feedback") return renderFeedback();
  if (group === "messages") return renderMessages();
  if (group === "versions") return renderVersions();
  if (group === "config") return renderConfig();
}

function syncFormTargetForGroup(group) {
  if (group === "messages" && !byId("messageId").value) resetMessageForm();
  if (group === "versions" && !byId("versionCode").value) resetVersionForm();
  if (group === "config" && !byId("configKey").value) resetConfigForm();
}

function syncSourceFilterButtons(group) {
  document.querySelectorAll(`[data-source-filter="${group}"]`).forEach((button) => {
    const active = button.dataset.sourceValue === (state.sourceFilters[group] || "all");
    button.classList.toggle("active", active);
    button.setAttribute("aria-pressed", active ? "true" : "false");
  });
}

function filterByModuleSource(rows, group) {
  const filter = state.sourceFilters[group] || "all";
  if (filter === "all") return rows;
  return rows.filter((item) => moduleSource(item, group) === filter);
}

function moduleSource(item, group) {
  if (group === "feedback") {
    if (String(item.id || "").startsWith("mini:") || String(item.source_label || "").includes("小程序")) return "mini";
    return "app";
  }
  if (group === "versions") {
    return versionPlatformValue(item.platform);
  }
  if (group === "config") {
    return sourceFromText(item.key || "");
  }
  return sourceFromText(item.source_key || "");
}

function sourceFromText(value) {
  const text = String(value || "").toLowerCase();
  if (!text) return "all";
  if (text.includes("mini") || text.includes("wechat") || text.includes("小程序") || /(^|[:_-])mp($|[:_-])/.test(text)) return "mini";
  if (text.includes("android") || /(^|[:_-])app($|[:_-])/.test(text) || text.startsWith("release:android:")) return "app";
  return "all";
}

function defaultTargetForGroup(group) {
  const filter = state.sourceFilters[group] || "all";
  if (group === "versions") {
    return ["android", "ios", "wechat_mini"].includes(filter) ? filter : "android";
  }
  if (filter === "app") return "app";
  if (filter === "all") return "mini";
  return filter;
}

function emptySourceText(group) {
  const filter = state.sourceFilters[group] || "all";
  if (group === "versions") {
    const platform = filter === "all" ? "" : versionPlatformLabel(filter);
    return platform ? `暂无 ${platform} 版本记录。保存版本时请选择对应平台。` : "暂无版本";
  }
  const source = filter === "mini" ? "小程序" : filter === "app" ? "App" : "";
  if (group === "messages") return source ? `暂无${source}消息。发布消息时请选择“${source}”。` : "暂无消息";
  if (group === "config") return source ? `暂无${source}远程配置。保存配置时请选择对应范围。` : "暂无配置";
  return "暂无数据";
}

function sourceKeyForTarget(target, rawValue) {
  const current = String(rawValue || "").trim();
  if (current) return current;
  const normalized = target === "app" ? "app" : target === "all" ? "global" : "mini";
  return `manual:${normalized}:${compactTimestamp()}`;
}

function normalizeConfigKey(rawValue, target) {
  const key = String(rawValue || "").trim();
  if (!key) return key;
  const source = sourceFromText(key);
  if (source !== "all" || target === "all") return key;
  return `${target === "app" ? "app" : "mini"}_${key}`;
}

function compactTimestamp() {
  const date = new Date();
  const pad = (value) => String(value).padStart(2, "0");
  return [
    date.getFullYear(),
    pad(date.getMonth() + 1),
    pad(date.getDate()),
    pad(date.getHours()),
    pad(date.getMinutes()),
    pad(date.getSeconds()),
  ].join("");
}

function updateMessageSourcePlaceholder() {
  const target = byId("messageTarget").value || "mini";
  const hint = target === "app" ? "manual:app:..." : target === "all" ? "manual:global:..." : "manual:mini:...";
  byId("messageSourceKey").placeholder = `留空自动生成 ${hint}`;
}

function updateVersionPlatformFields() {
  const platform = versionPlatformValue(byId("versionPlatform").value);
  const isAndroid = platform === "android";
  const labels = {
    android: {
      code: "versionCode",
      name: "versionName",
      url: "APK URL",
      backup: "备用 APK URL",
      sha: "APK SHA-256",
      size: "APK 文件大小 Byte",
      placeholder: "https://github.com/.../rongrong-ledger.apk",
    },
    ios: {
      code: "build number",
      name: "营销版本",
      url: "App Store / TestFlight URL（可选）",
      backup: "备用发布说明 URL（可选）",
      sha: "构建校验值（可选）",
      size: "构建大小 Byte（可选）",
      placeholder: "https://apps.apple.com/...",
    },
    wechat_mini: {
      code: "内部发布序号",
      name: "小程序版本号",
      url: "平台版本记录 URL（可选）",
      backup: "审核材料 URL（可选）",
      sha: "代码包校验值（可选）",
      size: "代码包大小 Byte（可选）",
      placeholder: "微信公众平台版本无需公开下载地址",
    },
  }[platform];

  byId("versionCodeLabel").textContent = labels.code;
  byId("versionNameLabel").textContent = labels.name;
  byId("artifactUrlLabel").textContent = labels.url;
  byId("backupArtifactUrlLabel").textContent = labels.backup;
  byId("artifactShaLabel").textContent = labels.sha;
  byId("artifactSizeLabel").textContent = labels.size;
  byId("apkUrl").placeholder = labels.placeholder;
  byId("backupApkUrl").placeholder = "";
  byId("sha256").placeholder = isAndroid ? "64 位小写十六进制" : "可留空";
  byId("fileSizeBytes").placeholder = isAndroid ? "真实 APK 字节数" : "可留空";

  ["apkUrl", "sha256", "fileSizeBytes"].forEach((id) => {
    byId(id).required = isAndroid;
  });
  byId("backupApkUrl").required = false;
  byId("mandatory").disabled = !isAndroid;
  if (!isAndroid) byId("mandatory").checked = false;
}

function updateConfigKeyPlaceholder() {
  const target = byId("configTarget").value || "mini";
  byId("configKey").placeholder = target === "app"
    ? "app_home_notice"
    : target === "all"
      ? "home_notice"
      : "mini_home_notice";
}

function moduleSourceLabel(item, group) {
  if (group === "versions") return versionPlatformLabel(item.platform);
  return {
    app: "App",
    mini: "小程序",
    all: "通用",
  }[moduleSource(item, group)] || "通用";
}

function versionPlatformValue(value) {
  const raw = String(value || "").trim().toLowerCase();
  if (raw === "ios") return "ios";
  if (raw === "mini_program" || raw === "wechat_mini" || raw === "mini" || raw === "wechat") return "wechat_mini";
  return "android";
}

function versionPlatformLabel(value) {
  return {
    android: "Android",
    ios: "iOS",
    wechat_mini: "微信小程序",
  }[versionPlatformValue(value)];
}

function releaseStageLabel(value) {
  return {
    candidate: "候选版",
    development: "开发版",
    review: "审核版",
    production: "正式版",
    retired: "已退役",
  }[String(value || "production")] || "未知阶段";
}

function artifactKindForPlatform(platform, hasUrl) {
  const normalized = versionPlatformValue(platform);
  if (normalized === "android") return "apk";
  if (normalized === "ios") return hasUrl ? "app_store" : "none";
  return hasUrl ? "wechat_build" : "none";
}

function sourceBadge(item, group) {
  return moduleSourceLabel(item, group);
}

function renderStackedBars(target, rows, fields) {
  const max = Math.max(1, ...rows.map((row) => fields.reduce((sum, field) => sum + Number(row[field] || 0), 0)));
  const bars = rows.map((row) => {
    const total = fields.reduce((sum, field) => sum + Number(row[field] || 0), 0);
    const segments = fields.map((field, index) => {
      const value = Number(row[field] || 0);
      const height = value > 0 ? Math.max(6, value / max * 100) : 0;
      return `<span class="bar-segment series-${index}" style="height:${height}%" title="${escapeHtml(field)}：${value}"></span>`;
    }).join("");
    return `<div class="bar-column"><div class="bar-stack">${segments}</div><small>${escapeHtml(row.date)}</small><b>${total}</b></div>`;
  }).join("");
  const legend = `<div class="chart-legend">${fields.map((field, index) => `<span><i class="series-${index}"></i>${escapeHtml(field)}</span>`).join("")}</div>`;
  target.innerHTML = rows.length ? `${legend}<div class="bar-grid">${bars}</div>` : `<p class="muted">暂无数据</p>`;
}

function renderSingleBars(target, rows) {
  const max = Math.max(1, ...rows.map((row) => Number(row.value || 0)));
  const bars = rows.map((row) => {
    const value = Number(row.value || 0);
    const height = value > 0 ? Math.max(6, value / max * 100) : 0;
    return `<div class="bar-column"><div class="bar-stack"><span class="bar-segment series-0" style="height:${height}%" title="${value}"></span></div><small>${escapeHtml(row.date)}</small><b>${value}</b></div>`;
  }).join("");
  target.innerHTML = rows.length ? `<div class="bar-grid">${bars}</div>` : `<p class="muted">暂无数据</p>`;
}

function renderStatusBars(target, rows) {
  const max = Math.max(1, ...rows.map((row) => Number(row.value || 0)));
  target.innerHTML = rows.map((row) => {
    const value = Number(row.value || 0);
    return `
      <div class="status-row">
        <span>${statusLabel(row.status)}</span>
        <div class="status-meter"><i style="width:${value / max * 100}%"></i></div>
        <strong>${value}</strong>
      </div>
    `;
  }).join("") || `<p class="muted">暂无数据</p>`;
}

function renderHorizontalStackedBars(target, rows, fields) {
  const legend = `<div class="chart-legend">${fields.map((field, index) => `<span><i class="series-${index}"></i>${escapeHtml(field)}</span>`).join("")}</div>`;
  const body = rows.map((row) => {
    const total = fields.reduce((sum, field) => sum + Number(row[field] || 0), 0);
    const segments = fields.map((field, index) => {
      const value = Number(row[field] || 0);
      const width = total > 0 ? value / total * 100 : 0;
      return `<i class="series-${index}" style="width:${width}%" title="${escapeHtml(field)}：${value}"></i>`;
    }).join("");
    return `
      <div class="hbar-row">
        <span>${escapeHtml(row.label || row.date || "-")}</span>
        <div class="hbar-track">${segments}</div>
        <strong>${total}</strong>
      </div>
    `;
  }).join("");
  target.innerHTML = rows.length ? `${legend}<div class="hbar-list">${body}</div>` : `<p class="muted">暂无数据</p>`;
}

function renderActivity(rows) {
  els.activityRows.innerHTML = rows.map((row) => `
    <tr>
      <td>${escapeHtml(row.label)}</td>
      <td><strong>${escapeHtml(row.value ?? "-")}</strong></td>
      <td>${escapeHtml(row.evidence || "")}</td>
    </tr>
  `).join("") || `<tr><td colspan="3">暂无今日行为数据</td></tr>`;
}

function openUserModal(key) {
  const separator = key.indexOf(":");
  const sourceKey = separator >= 0 ? key.slice(0, separator) : "";
  const userId = separator >= 0 ? key.slice(separator + 1) : key;
  const user = (state.dashboard?.users || []).find((item) => item.source_key === sourceKey && item.user_id === userId);
  if (!user) return;
  const feedback = (state.dashboard?.feedback || []).filter((item) => item.user_id === user.user_id);
  els.userModalSource.textContent = user.source || "User Detail";
  els.userModalTitle.textContent = user.display_name || shortId(user.user_id);
  els.userModalBody.innerHTML = `
    <section class="detail-grid">
      ${detailItem("用户 ID", user.account_no || "未设置")}
      ${detailItem("云端编号", shortId(user.user_id))}
      ${detailItem("联系方式", user.email || user.contact || "未填写")}
      ${detailItem("设备", deviceLabel(user))}
      ${detailItem("版本", user.app_version ? `v${user.app_version}` : "未收集")}
      ${detailItem("性别", genderLabel(user.gender))}
      ${detailItem("年龄段", user.age_bucket || "未填写")}
      ${detailItem("生日", user.birth_date || "未填写")}
      ${detailItem("地区", user.region || "未填写")}
      ${detailItem("个性签名", user.signature || "未填写")}
      ${detailItem("注册时间", formatTime(user.registered_at))}
      ${detailItem("最后活跃", formatTime(user.last_seen_at || user.last_login_at))}
      ${detailItem("选日活跃", formatBool(user.today_logged_in))}
      ${detailItem("累计账目", Number(user.total_records || 0))}
      ${detailItem("累计反馈", Number(user.feedback_count || 0))}
    </section>
    <section class="detail-section">
      <h3>活动趋势</h3>
      <p class="muted">${escapeHtml(user.evidence || "")}</p>
      ${detailCharts([
        ["近 7 日活动", user.activity_week || []],
        ["近 30 日活动", user.activity_month || []],
        ["近 12 月活动", user.activity_year || []],
      ])}
    </section>
    <section class="detail-section">
      <h3>记账趋势</h3>
      ${detailCharts([
        ["近 7 日记账", user.record_week || []],
        ["近 30 日记账", user.record_month || []],
        ["近 12 月记账", user.record_year || []],
      ])}
    </section>
    <section class="detail-section">
      <h3>昵称改名记录</h3>
      ${(user.name_history || []).length ? (user.name_history || []).map((item) => `
        <article class="feedback-card">
          <div><strong>${escapeHtml(item.old_display_name || "-")} → ${escapeHtml(item.new_display_name || "-")}</strong><span>${formatTime(item.changed_at)}</span></div>
          <small>${escapeHtml(item.source || "android")}</small>
        </article>
      `).join("") : `<p class="muted">暂无改名记录。</p>`}
    </section>
    <section class="detail-section">
      <h3>反馈记录</h3>
      ${feedback.length ? feedback.map((item) => `
        <article class="feedback-card">
          <div><strong>${statusLabel(item.status)}</strong><span>${formatTime(item.created_at)}</span></div>
          <p>${escapeHtml(item.content || "")}</p>
          ${item.developer_reply ? `<p class="reply-preview">回复：${escapeHtml(item.developer_reply)}</p>` : ""}
          <small>${escapeHtml(item.source_label || "")} · ${escapeHtml(item.page || "-")}</small>
        </article>
      `).join("") : `<p class="muted">这个用户暂无反馈记录。</p>`}
    </section>
  `;
  els.userModal.classList.remove("hidden");
}

function closeUserModal() {
  els.userModal.classList.add("hidden");
}

function detailItem(label, value) {
  return `<div class="detail-item"><span>${escapeHtml(label)}</span><strong>${escapeHtml(value ?? "-")}</strong></div>`;
}

function detailCharts(items) {
  return `<div class="detail-charts">${items.map(([title, rows]) => `
    <div class="detail-chart">
      <div class="item-title">${escapeHtml(title)}</div>
      ${inlineBars(rows || [])}
    </div>
  `).join("")}</div>`;
}

function inlineBars(rows) {
  if (!rows.length) return `<p class="muted">暂无数据</p>`;
  const max = Math.max(1, ...rows.map((row) => Number(row.value || 0)));
  return `<div class="inline-bars">${rows.map((row) => {
    const value = Number(row.value || 0);
    const height = value > 0 ? Math.max(5, value / max * 100) : 0;
    return `<div class="inline-bar"><i style="height:${height}%"></i><small>${escapeHtml(row.date)}</small><b>${value}</b></div>`;
  }).join("")}</div>`;
}

function switchTab(tab) {
  state.activeTab = tab;
  document.querySelectorAll(".tab").forEach((button) => button.classList.toggle("active", button.dataset.tab === tab));
  document.querySelectorAll(".tab-panel").forEach((panel) => panel.classList.add("hidden"));
  byId(`${tab}Tab`).classList.remove("hidden");
}

async function adminAction(action, payload) {
  await ensureFreshSession();
  let response = await adminRequest(action, payload);
  if (response.status === 401) {
    await ensureFreshSession(true);
    response = await adminRequest(action, payload);
  }
  const data = await response.json().catch(() => ({}));
  if (!response.ok || data.error) {
    if (response.status === 401) expireSession();
    throw new Error(data.error || `请求失败 ${response.status}`);
  }
  return data;
}

async function adminRequest(action, payload) {
  const endpoint = `${state.settings.supabaseUrl}/functions/v1/admin-console`;
  try {
    return await fetch(endpoint, {
      method: "POST",
      headers: {
        ...baseHeaders(),
        Authorization: `Bearer ${state.session.access_token}`,
      },
      body: JSON.stringify({ action, ...payload }),
    });
  } catch (error) {
    if (state.settings.supabaseUrl !== DEFAULT_SETTINGS.supabaseUrl) {
      state.settings = { ...DEFAULT_SETTINGS };
      saveJson(STORAGE_KEY, state.settings);
      byId("supabaseUrl").value = state.settings.supabaseUrl;
      byId("supabaseAnonKey").value = state.settings.supabaseAnonKey;
      return adminRequest(action, payload);
    }
    throw new Error(`无法连接管理函数：当前连接地址是 ${state.settings.supabaseUrl}。请刷新页面；如果仍失败，点“连接设置”恢复默认连接后重新登录。`);
  }
}

async function ensureFreshSession(force = false) {
  if (!state.session?.access_token) throw new Error("请先登录");
  if (!force && !shouldRefreshSession()) return;
  if (!state.session.refresh_token) {
    expireSession();
    throw new Error("登录已过期，请重新登录");
  }

  const response = await fetch(`${state.settings.supabaseUrl}/auth/v1/token?grant_type=refresh_token`, {
    method: "POST",
    headers: baseHeaders(),
    body: JSON.stringify({ refresh_token: state.session.refresh_token }),
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    expireSession();
    throw new Error(data.error_description || data.msg || "登录已过期，请重新登录");
  }
  state.session = normalizeSession({ ...state.session, ...data });
  saveSession(state.session);
  renderShell();
}

function shouldRefreshSession() {
  const expiresAt = Number(state.session?.expires_at || 0);
  if (!expiresAt) return false;
  return expiresAt * 1000 <= Date.now() + 60_000;
}

function normalizeSession(session) {
  const expiresIn = Number(session.expires_in || 0);
  const expiresAt = Number(session.expires_at || 0) ||
    (expiresIn > 0 ? Math.floor(Date.now() / 1000) + expiresIn : 0);
  return { ...session, expires_at: expiresAt };
}

function expireSession() {
  state.session = null;
  state.dashboard = null;
  clearSession();
  renderShell();
}

function baseHeaders() {
  return {
    apikey: state.settings.supabaseAnonKey,
    "content-type": "application/json",
  };
}

function isReady() {
  return Boolean(state.settings.supabaseUrl && state.settings.supabaseAnonKey && state.session?.access_token);
}

function normalizeSupabaseUrl(value) {
  try {
    const url = new URL(String(value || "").trim());
    const hostAllowed = /^[a-z0-9-]+\.supabase\.co$/i.test(url.hostname);
    if (url.protocol !== "https:" || !hostAllowed) return "";
    return `${url.origin}`.replace(/\/$/, "");
  } catch {
    return "";
  }
}

function byId(id) {
  return document.getElementById(id);
}

function loadJson(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function loadSettings() {
  const settings = loadJson(STORAGE_KEY, DEFAULT_SETTINGS);
  const supabaseUrl = normalizeSupabaseUrl(settings.supabaseUrl);
  const supabaseAnonKey = String(settings.supabaseAnonKey || "").trim();
  if (!supabaseUrl || !supabaseAnonKey) {
    localStorage.removeItem(STORAGE_KEY);
    clearSession();
    return { ...DEFAULT_SETTINGS };
  }
  return { supabaseUrl, supabaseAnonKey };
}

function saveJson(key, value) {
  localStorage.setItem(key, JSON.stringify(value));
}

function loadSession() {
  const current = loadStorageJson(sessionStorage, SESSION_KEY, null);
  if (current) return current;

  // One-time migration: older builds persisted access tokens in localStorage.
  const legacy = loadStorageJson(localStorage, SESSION_KEY, null);
  localStorage.removeItem(SESSION_KEY);
  if (legacy) sessionStorage.setItem(SESSION_KEY, JSON.stringify(legacy));
  return legacy;
}

function saveSession(value) {
  localStorage.removeItem(SESSION_KEY);
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(value));
}

function clearSession() {
  sessionStorage.removeItem(SESSION_KEY);
  localStorage.removeItem(SESSION_KEY);
}

function loadStorageJson(storage, key, fallback) {
  try {
    const raw = storage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#039;",
  }[char]));
}

function cssEscape(value) {
  if (window.CSS && typeof window.CSS.escape === "function") return window.CSS.escape(String(value));
  return String(value).replace(/["\\]/g, "\\$&");
}

function localDateKey(value = new Date()) {
  const date = value instanceof Date ? value : new Date(value);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function formatTime(value) {
  const number = Number(value);
  if (!number) return "-";
  return new Intl.DateTimeFormat("zh-CN", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(new Date(number));
}

function formatMoney(value) {
  return new Intl.NumberFormat("zh-CN", {
    style: "currency",
    currency: "CNY",
    maximumFractionDigits: 2,
  }).format(Number(value || 0) / 100);
}

function bytesLabel(value) {
  const bytes = Number(value || 0);
  if (!bytes) return "0 B";
  const units = ["B", "KB", "MB", "GB", "TB"];
  let size = bytes;
  let index = 0;
  while (size >= 1024 && index < units.length - 1) {
    size /= 1024;
    index += 1;
  }
  return `${size >= 10 || index === 0 ? size.toFixed(0) : size.toFixed(1)} ${units[index]}`;
}

function percentLabel(value, limit) {
  const cap = Number(limit || 0);
  if (!cap) return "未接入";
  return `${(Number(value || 0) / cap * 100).toFixed(1)}%`;
}

function formatBool(value) {
  return value ? "是" : "否";
}

function genderLabel(value) {
  return {
    female: "女",
    male: "男",
    other: "其他",
    prefer_not: "未透露",
  }[value] || "未填写";
}

function deviceLabel(item) {
  const brand = String(item.device_brand || "").trim();
  return brand || "未收集";
}

function shortId(value) {
  const text = String(value || "");
  return text ? text.slice(0, 8) : "-";
}

function statusLabel(status) {
  return {
    new: "新反馈",
    triaged: "处理中",
    done: "已处理",
    ignored: "忽略",
  }[status] || status || "-";
}

function toast(message, isError = false) {
  els.toast.textContent = message;
  els.toast.style.background = isError ? "var(--danger)" : "var(--ink)";
  els.toast.classList.remove("hidden");
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => els.toast.classList.add("hidden"), 2600);
}

function throwToast(message) {
  toast(message, true);
  throw new Error(message);
}
