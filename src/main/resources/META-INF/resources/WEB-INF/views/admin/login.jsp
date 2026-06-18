<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>RE:DAY Admin</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <style>
    body { background: #0f0f1a; min-height: 100vh; display: flex; align-items: center; justify-content: center; }
    .card { background: #1a1a2e; border: 1px solid #e63f4e33; border-radius: 16px; }
    .card-title { color: #e63f4e; font-weight: 700; }
    .form-control { background: #0f0f1a; border-color: #333; color: #fff; }
    .form-control:focus { background: #0f0f1a; border-color: #e63f4e; color: #fff; box-shadow: 0 0 0 .2rem #e63f4e33; }
    .btn-primary { background: #e63f4e; border-color: #e63f4e; }
    .btn-primary:hover { background: #c8303e; border-color: #c8303e; }
    .logo { font-size: 2rem; font-weight: 900; color: #e63f4e; letter-spacing: -1px; }
  </style>
</head>
<body>
  <div class="card p-5 shadow-lg" style="width:380px">
    <div class="text-center mb-4">
      <div class="logo">RE:DAY</div>
      <div class="text-muted small mt-1">Admin Console</div>
    </div>
    <% if ("1".equals(request.getParameter("error"))) { %>
      <div class="alert alert-danger py-2 small">비밀번호가 틀렸습니다.</div>
    <% } %>
    <form method="post" action="/admin/login">
      <div class="mb-3">
        <label class="form-label text-secondary small">관리자 비밀번호</label>
        <input type="password" name="password" class="form-control" autofocus placeholder="••••••••">
      </div>
      <button type="submit" class="btn btn-primary w-100 fw-bold">로그인</button>
    </form>
  </div>
</body>
</html>
