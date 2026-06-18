<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>RE:DAY Admin</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <style>
    :root { --primary:#e63f4e; --bg:#0f0f1a; --card:#1a1a2e; --border:#2a2a3e; }
    body { background:var(--bg); color:#e0e0e0; font-family:'Segoe UI',sans-serif; }
    .navbar { background:var(--card)!important; border-bottom:1px solid var(--border); }
    .navbar-brand { color:var(--primary)!important; font-weight:900; font-size:1.3rem; }
    .nav-tabs { border-color:var(--border); }
    .nav-tabs .nav-link { color:#888; border:none; border-bottom:2px solid transparent; }
    .nav-tabs .nav-link:hover { color:#ccc; border-color:transparent; }
    .nav-tabs .nav-link.active { color:var(--primary); background:transparent; border-bottom:2px solid var(--primary); }
    .card { background:var(--card); border:1px solid var(--border); border-radius:12px; }
    .form-control, .form-select { background:#0f0f1a; border-color:var(--border); color:#e0e0e0; }
    .form-control:focus, .form-select:focus { background:#0f0f1a; border-color:var(--primary); color:#e0e0e0; box-shadow:0 0 0 .2rem #e63f4e22; }
    .btn-primary { background:var(--primary); border-color:var(--primary); }
    .btn-primary:hover { background:#c8303e; border-color:#c8303e; }
    .btn-outline-secondary { border-color:var(--border); color:#888; }
    .btn-outline-secondary:hover { background:var(--border); color:#ccc; }
    .badge-grok { background:#7c3aed; }
    .badge-deepseek { background:#0ea5e9; }
    .table { color:#ccc; }
    .table thead th { color:#888; border-color:var(--border); font-size:.75rem; text-transform:uppercase; }
    .table td { border-color:var(--border); vertical-align:middle; }
    .prompt-box { background:#0a0a14; border:1px solid var(--border); border-radius:8px; padding:1rem; font-family:monospace; font-size:.8rem; line-height:1.6; white-space:pre-wrap; word-break:break-all; max-height:300px; overflow-y:auto; color:#a0e0a0; }
    .prompt-box.user { color:#a0c0f0; }
    .prompt-box.result { color:#f0c060; }
    .section-title { color:#888; font-size:.7rem; text-transform:uppercase; letter-spacing:.1em; margin-bottom:.5rem; }
    .spinner-border { width:1.2rem; height:1.2rem; }
    .log-row:hover { background:#1e1e30; cursor:pointer; }
    .tag { display:inline-block; padding:.15rem .5rem; border-radius:4px; font-size:.7rem; font-weight:600; margin-right:.3rem; }
    .elapsed { color:#888; font-size:.75rem; }
    textarea.form-control { min-height:120px; resize:vertical; }
    .persona-card { border:1px solid var(--border); border-radius:8px; padding:1rem; margin-bottom:.75rem; transition:.2s; }
    .persona-card:hover { border-color:#e63f4e55; }
    .template-card { border:1px solid var(--border); border-radius:8px; padding:1rem; margin-bottom:.75rem; }
    #toastBox { position:fixed; bottom:1.5rem; right:1.5rem; z-index:9999; }
  </style>
</head>
<body>

<!-- Navbar -->
<nav class="navbar px-4 mb-0">
  <span class="navbar-brand">RE:DAY Admin</span>
  <div class="d-flex align-items-center gap-3">
    <span class="text-secondary small">AI 프롬프트 관리 콘솔</span>
    <a href="/admin/logout" class="btn btn-sm btn-outline-secondary">로그아웃</a>
  </div>
</nav>

<!-- Tabs -->
<div class="container-fluid px-4 pt-3">
  <ul class="nav nav-tabs mb-4" id="mainTabs">
    <li class="nav-item"><a class="nav-link active" data-bs-toggle="tab" href="#tab-personas"><i class="bi bi-person-badge me-1"></i>페르소나</a></li>
    <li class="nav-item"><a class="nav-link"        data-bs-toggle="tab" href="#tab-templates"><i class="bi bi-file-code me-1"></i>프롬프트 템플릿</a></li>
    <li class="nav-item"><a class="nav-link"        data-bs-toggle="tab" href="#tab-test"><i class="bi bi-play-circle me-1"></i>LLM 테스트</a></li>
    <li class="nav-item"><a class="nav-link"        data-bs-toggle="tab" href="#tab-logs"><i class="bi bi-journal-text me-1"></i>실행 로그</a></li>
  </ul>

  <div class="tab-content">

    <!-- ═══ TAB 1: 페르소나 ═══════════════════════════════════════ -->
    <div class="tab-pane fade show active" id="tab-personas">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h6 class="mb-0 text-white">AI 페르소나 관리</h6>
      </div>
      <div id="personaList">
        <c:forEach var="p" items="${personas}">
          <div class="persona-card" id="pcard-${p.personaId}">
            <div class="d-flex align-items-center gap-2 mb-2">
              <span style="font-size:1.5rem">${p.emoji}</span>
              <strong class="text-white">${p.personaNm}</strong>
              <span class="tag ${p.useGrok ? 'badge-grok' : 'badge-deepseek'} text-white ms-1">
                ${p.useGrok ? 'Grok' : 'DeepSeek'}
              </span>
              <span class="tag ms-auto ${p.useYn eq 'Y' ? 'bg-success' : 'bg-secondary'} text-white">
                ${p.useYn eq 'Y' ? '활성' : '비활성'}
              </span>
            </div>
            <div class="mb-2">
              <div class="section-title">페르소나 설명 (시스템 프롬프트 [페르소나] 섹션)</div>
              <textarea class="form-control form-control-sm" id="pdesc-${p.personaId}" rows="5">${p.personaDesc}</textarea>
            </div>
            <div class="row g-2 mb-2">
              <div class="col-4">
                <label class="section-title">이름</label>
                <input class="form-control form-control-sm" id="pnm-${p.personaId}" value="${p.personaNm}">
              </div>
              <div class="col-2">
                <label class="section-title">이모지</label>
                <input class="form-control form-control-sm" id="pemoji-${p.personaId}" value="${p.emoji}">
              </div>
              <div class="col-2">
                <label class="section-title">LLM</label>
                <select class="form-select form-select-sm" id="pgrok-${p.personaId}">
                  <option value="Y" ${p.useGrok ? 'selected' : ''}>Grok</option>
                  <option value="N" ${!p.useGrok ? 'selected' : ''}>DeepSeek</option>
                </select>
              </div>
              <div class="col-2">
                <label class="section-title">순서</label>
                <input type="number" class="form-control form-control-sm" id="porder-${p.personaId}" value="${p.displayOrder}">
              </div>
              <div class="col-2">
                <label class="section-title">사용여부</label>
                <select class="form-select form-select-sm" id="puseyn-${p.personaId}">
                  <option value="Y" ${p.useYn eq 'Y' ? 'selected' : ''}>Y</option>
                  <option value="N" ${p.useYn ne 'Y' ? 'selected' : ''}>N</option>
                </select>
              </div>
            </div>
            <button class="btn btn-sm btn-primary" onclick="savePersona('${p.personaId}')">
              <i class="bi bi-check-lg me-1"></i>저장
            </button>
          </div>
        </c:forEach>
      </div>
    </div>

    <!-- ═══ TAB 2: 프롬프트 템플릿 ══════════════════════════════════ -->
    <div class="tab-pane fade" id="tab-templates">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h6 class="mb-0 text-white">프롬프트 템플릿 관리</h6>
        <span class="text-secondary small">시스템 프롬프트 구성 블록을 편집합니다.</span>
      </div>
      <div id="templateList">
        <c:forEach var="t" items="${templates}">
          <div class="template-card">
            <div class="d-flex align-items-center gap-2 mb-2">
              <code class="text-warning">${t.templateId}</code>
              <span class="text-secondary small">${t.templateNm}</span>
              <span class="tag ms-auto ${t.useYn eq 'Y' ? 'bg-success' : 'bg-secondary'} text-white">${t.useYn eq 'Y' ? '활성' : '비활성'}</span>
            </div>
            <div class="mb-1 text-muted" style="font-size:.75rem">
              <c:choose>
                <c:when test="${t.templateId eq 'INJECTION_GUARD'}">📌 인젝션 방어 - 시스템 프롬프트 첫 번째 블록</c:when>
                <c:when test="${t.templateId eq 'ROLE_LOCK'}">🔒 역할 고정 - 시스템 프롬프트 두 번째 블록</c:when>
                <c:when test="${t.templateId eq 'OUTPUT_RULE'}">📝 출력 규칙 - 시스템 프롬프트 마지막 블록</c:when>
                <c:when test="${t.templateId eq 'USER_WRAPPER'}">💬 유저 메시지 래퍼 - {content} 자리에 일기 내용 삽입</c:when>
                <c:otherwise>기타 템플릿</c:otherwise>
              </c:choose>
            </div>
            <textarea class="form-control form-control-sm mb-2" id="tcontent-${t.templateId}" rows="6">${t.content}</textarea>
            <div class="d-flex gap-2">
              <button class="btn btn-sm btn-primary" onclick="saveTemplate('${t.templateId}')">
                <i class="bi bi-check-lg me-1"></i>저장
              </button>
              <select class="form-select form-select-sm w-auto" id="tuseyn-${t.templateId}">
                <option value="Y" ${t.useYn eq 'Y' ? 'selected' : ''}>사용</option>
                <option value="N" ${t.useYn ne 'Y' ? 'selected' : ''}>미사용</option>
              </select>
            </div>
          </div>
        </c:forEach>
      </div>
    </div>

    <!-- ═══ TAB 3: LLM 테스트 ═════════════════════════════════════ -->
    <div class="tab-pane fade" id="tab-test">
      <div class="row g-4">
        <!-- 좌측: 입력 -->
        <div class="col-lg-4">
          <div class="card p-3">
            <h6 class="text-white mb-3"><i class="bi bi-pencil-square me-1"></i>테스트 입력</h6>
            <div class="mb-3">
              <div class="section-title">페르소나 선택</div>
              <select class="form-select" id="testPersonaId">
                <c:forEach var="p" items="${personas}">
                  <option value="${p.personaId}">${p.emoji} ${p.personaNm}</option>
                </c:forEach>
              </select>
            </div>
            <div class="mb-3">
              <div class="section-title">일기 내용 (원본)</div>
              <textarea class="form-control" id="testDiaryContent" rows="8"
                placeholder="LLM에 전달할 일기 내용을 입력하세요..."></textarea>
            </div>
            <div class="d-grid gap-2">
              <button class="btn btn-outline-secondary" onclick="previewPrompt()" id="btnPreview">
                <i class="bi bi-eye me-1"></i>프롬프트 미리보기 (LLM 호출 없음)
              </button>
              <button class="btn btn-primary" onclick="runTest()" id="btnRun">
                <i class="bi bi-play-fill me-1"></i>LLM 실행 &amp; 로그 저장
              </button>
            </div>
          </div>
        </div>

        <!-- 우측: 프롬프트 + 결과 -->
        <div class="col-lg-8">
          <div id="testResult" style="display:none">
            <!-- 메타 -->
            <div class="d-flex align-items-center gap-3 mb-3">
              <span id="rProvider" class="tag text-white"></span>
              <span id="rElapsed" class="elapsed"></span>
              <span id="rLogId" class="text-secondary small"></span>
            </div>

            <!-- 시스템 프롬프트 -->
            <div class="mb-3">
              <div class="section-title"><i class="bi bi-cpu me-1"></i>System Prompt — LLM에 전달된 전문</div>
              <pre class="prompt-box" id="rSystemPrompt"></pre>
            </div>

            <!-- 유저 메시지 -->
            <div class="mb-3">
              <div class="section-title"><i class="bi bi-chat-left me-1"></i>User Message — LLM에 전달된 전문</div>
              <pre class="prompt-box user" id="rUserMessage"></pre>
            </div>

            <!-- LLM 결과 -->
            <div id="resultSection" style="display:none">
              <div class="section-title"><i class="bi bi-stars me-1"></i>LLM 결과</div>
              <pre class="prompt-box result" id="rLlmResult"></pre>
            </div>
          </div>

          <div id="testPlaceholder" class="text-center text-secondary py-5">
            <i class="bi bi-arrow-left-circle" style="font-size:2rem"></i>
            <p class="mt-2">일기 내용을 입력하고 버튼을 눌러주세요</p>
          </div>

          <div id="testLoading" style="display:none" class="text-center py-5">
            <div class="spinner-border text-primary me-2"></div>
            <span class="text-secondary">LLM 응답 대기 중...</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ═══ TAB 4: 실행 로그 ══════════════════════════════════════ -->
    <div class="tab-pane fade" id="tab-logs">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h6 class="mb-0 text-white">LLM 실행 로그</h6>
        <button class="btn btn-sm btn-outline-secondary" onclick="loadLogs(0)">
          <i class="bi bi-arrow-clockwise me-1"></i>새로고침
        </button>
      </div>
      <div class="table-responsive">
        <table class="table table-hover table-sm">
          <thead><tr>
            <th>#</th><th>페르소나</th><th>입력(일기)</th>
            <th>System Prompt</th><th>User Message</th>
            <th>LLM 결과</th><th>Provider</th><th>응답ms</th><th>일시</th>
          </tr></thead>
          <tbody id="logTableBody">
            <tr><td colspan="9" class="text-center text-secondary py-4">로그 탭을 클릭하면 자동 로드됩니다</td></tr>
          </tbody>
        </table>
      </div>
      <nav><ul class="pagination pagination-sm justify-content-center" id="logPagination"></ul></nav>

      <!-- 로그 상세 모달 -->
      <div class="modal fade" id="logModal" tabindex="-1">
        <div class="modal-dialog modal-xl modal-dialog-scrollable">
          <div class="modal-content" style="background:var(--card);border:1px solid var(--border)">
            <div class="modal-header border-secondary">
              <h6 class="modal-title text-white">로그 상세 <span id="mLogId" class="text-secondary small"></span></h6>
              <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
              <div class="row g-3">
                <div class="col-md-6">
                  <div class="section-title">페르소나 / Provider / 소요시간</div>
                  <div class="d-flex gap-2 mb-3">
                    <span id="mPersona" class="tag text-white"></span>
                    <span id="mProvider" class="tag text-white"></span>
                    <span id="mElapsed" class="elapsed"></span>
                  </div>
                  <div class="section-title">원본 일기 내용 (입력)</div>
                  <pre class="prompt-box" style="color:#ccc" id="mDiaryContent"></pre>
                </div>
                <div class="col-md-6">
                  <div class="section-title">LLM 결과</div>
                  <pre class="prompt-box result" id="mLlmResult"></pre>
                </div>
                <div class="col-12">
                  <div class="section-title">System Prompt — LLM에 전달된 전문</div>
                  <pre class="prompt-box" id="mSystemPrompt"></pre>
                </div>
                <div class="col-12">
                  <div class="section-title">User Message — LLM에 전달된 전문</div>
                  <pre class="prompt-box user" id="mUserMessage"></pre>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div><!-- /tab-content -->
</div>

<!-- Toast -->
<div id="toastBox"></div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
const $ = id => document.getElementById(id);

// ── Toast ──────────────────────────────────────────────────────────────
function toast(msg, type='success') {
  const id = 't' + Date.now();
  const el = document.createElement('div');
  el.className = `toast align-items-center text-white bg-${type === 'success' ? 'success' : 'danger'} border-0 show mb-2`;
  el.setAttribute('role','alert');
  el.innerHTML = `<div class="d-flex"><div class="toast-body">${msg}</div>
    <button type="button" class="btn-close btn-close-white ms-auto me-2" onclick="this.parentElement.parentElement.remove()"></button></div>`;
  $('toastBox').appendChild(el);
  setTimeout(() => el.remove(), 3000);
}

// ── 페르소나 저장 ─────────────────────────────────────────────────────
async function savePersona(id) {
  const body = {
    personaNm:    $('pnm-'+id).value,
    emoji:        $('pemoji-'+id).value,
    useGrok:      $('pgrok-'+id).value,
    personaDesc:  $('pdesc-'+id).value,
    displayOrder: parseInt($('porder-'+id).value),
    useYn:        $('puseyn-'+id).value
  };
  const r = await fetch('/admin/api/personas/'+id, {method:'PUT', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)});
  r.ok ? toast('페르소나 저장 완료') : toast('저장 실패', 'danger');
}

// ── 템플릿 저장 ──────────────────────────────────────────────────────
async function saveTemplate(id) {
  const body = { content: $('tcontent-'+id).value, useYn: $('tuseyn-'+id).value };
  const r = await fetch('/admin/api/templates/'+id, {method:'PUT', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)});
  r.ok ? toast('템플릿 저장 완료') : toast('저장 실패', 'danger');
}

// ── 테스트: 미리보기 ──────────────────────────────────────────────────
async function previewPrompt() {
  const diary = $('testDiaryContent').value.trim();
  if (!diary) { toast('일기 내용을 입력하세요', 'danger'); return; }
  const personaId = $('testPersonaId').value;
  setTestLoading(true);
  const r = await fetch('/admin/api/test/preview', {method:'POST', headers:{'Content-Type':'application/json'},
    body: JSON.stringify({diaryContent: diary, personaId})});
  setTestLoading(false);
  if (!r.ok) { toast('미리보기 실패', 'danger'); return; }
  const d = await r.json();
  showTestResult({systemPrompt: d.data.systemPrompt, userMessage: d.data.userMessage}, false);
}

// ── 테스트: LLM 실행 ──────────────────────────────────────────────────
async function runTest() {
  const diary = $('testDiaryContent').value.trim();
  if (!diary) { toast('일기 내용을 입력하세요', 'danger'); return; }
  const personaId = $('testPersonaId').value;
  setTestLoading(true);
  const r = await fetch('/admin/api/test/run', {method:'POST', headers:{'Content-Type':'application/json'},
    body: JSON.stringify({diaryContent: diary, personaId})});
  setTestLoading(false);
  if (!r.ok) { toast('LLM 실행 실패', 'danger'); return; }
  const d = await r.json();
  showTestResult(d.data, true);
  toast('LLM 실행 완료 · 로그 저장됨');
}

function setTestLoading(on) {
  $('testLoading').style.display     = on ? 'block' : 'none';
  $('testPlaceholder').style.display = 'none';
  $('testResult').style.display      = on ? 'none' : 'block';
  $('btnPreview').disabled = on;
  $('btnRun').disabled     = on;
}

function showTestResult(d, showLlm) {
  $('testResult').style.display  = 'block';
  $('testPlaceholder').style.display = 'none';
  $('rSystemPrompt').textContent = d.systemPrompt || '';
  $('rUserMessage').textContent  = d.userMessage  || '';
  const pTag = $('rProvider');
  if (d.provider) {
    pTag.textContent  = d.provider.toUpperCase();
    pTag.className    = 'tag text-white ' + (d.provider === 'grok' ? 'badge-grok' : 'badge-deepseek');
  } else { pTag.textContent = ''; }
  $('rElapsed').textContent = d.elapsedMs ? d.elapsedMs + ' ms' : '';
  $('rLogId').textContent   = d.logId    ? 'Log #' + d.logId   : '';
  const rs = $('resultSection');
  if (showLlm && d.llmResult) {
    rs.style.display = 'block';
    $('rLlmResult').textContent = d.llmResult;
  } else { rs.style.display = 'none'; }
}

// ── 로그 목록 ─────────────────────────────────────────────────────────
let currentPage = 0;

async function loadLogs(page) {
  currentPage = page;
  const r = await fetch('/admin/api/logs?page='+page+'&size=20');
  if (!r.ok) { toast('로그 로드 실패', 'danger'); return; }
  const d = await r.json();
  const pg = d.data;
  renderLogTable(pg.content);
  renderPagination(pg.number, pg.totalPages);
}

function renderLogTable(rows) {
  const tb = $('logTableBody');
  if (!rows || rows.length === 0) {
    tb.innerHTML = '<tr><td colspan="9" class="text-center text-secondary py-4">로그 없음</td></tr>';
    return;
  }
  tb.innerHTML = rows.map(r => `
    <tr class="log-row" onclick="showLogDetail(${JSON.stringify(r).replace(/"/g,'&quot;')})">
      <td class="text-secondary">#${r.logId}</td>
      <td><span class="text-white">${r.personaId || '-'}</span></td>
      <td style="max-width:150px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${esc(r.diaryContent||'')}</td>
      <td style="max-width:150px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:#a0e0a0">${esc((r.systemPrompt||'').substring(0,60))}…</td>
      <td style="max-width:150px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:#a0c0f0">${esc((r.userMessage||'').substring(0,60))}…</td>
      <td style="max-width:150px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:#f0c060">${esc((r.llmResult||'').substring(0,60))}…</td>
      <td><span class="tag text-white ${r.provider==='grok'?'badge-grok':'badge-deepseek'}">${r.provider||'-'}</span></td>
      <td class="elapsed">${r.elapsedMs||'-'}</td>
      <td class="text-secondary" style="font-size:.72rem;white-space:nowrap">${(r.createdAt||'').substring(0,16)}</td>
    </tr>`).join('');
}

function renderPagination(cur, total) {
  const pg = $('logPagination');
  if (total <= 1) { pg.innerHTML = ''; return; }
  let html = '';
  if (cur > 0) html += `<li class="page-item"><a class="page-link bg-transparent text-secondary border-secondary" href="#" onclick="loadLogs(${cur-1})">‹</a></li>`;
  for (let i = Math.max(0,cur-2); i <= Math.min(total-1,cur+2); i++) {
    html += `<li class="page-item ${i===cur?'active':''}"><a class="page-link ${i===cur?'bg-primary border-primary':' bg-transparent text-secondary border-secondary'}" href="#" onclick="loadLogs(${i})">${i+1}</a></li>`;
  }
  if (cur < total-1) html += `<li class="page-item"><a class="page-link bg-transparent text-secondary border-secondary" href="#" onclick="loadLogs(${cur+1})">›</a></li>`;
  pg.innerHTML = html;
}

function showLogDetail(r) {
  $('mLogId').textContent      = '#' + r.logId;
  $('mPersona').textContent    = r.personaId || '-';
  $('mPersona').className      = 'tag bg-secondary text-white';
  $('mProvider').textContent   = (r.provider||'-').toUpperCase();
  $('mProvider').className     = 'tag text-white ' + (r.provider==='grok'?'badge-grok':'badge-deepseek');
  $('mElapsed').textContent    = (r.elapsedMs||'?') + ' ms';
  $('mDiaryContent').textContent = r.diaryContent || '';
  $('mSystemPrompt').textContent = r.systemPrompt || '';
  $('mUserMessage').textContent  = r.userMessage  || '';
  $('mLlmResult').textContent    = r.llmResult    || '';
  new bootstrap.Modal($('logModal')).show();
}

function esc(s) { return (s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;'); }

// ── 로그 탭 클릭 시 자동 로드 ─────────────────────────────────────────
document.querySelector('[href="#tab-logs"]').addEventListener('shown.bs.tab', () => loadLogs(0));
</script>
</body>
</html>
