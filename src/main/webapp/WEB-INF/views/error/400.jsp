<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>400 Bad Request</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <style>
        .error-container { text-align: center; padding: 100px; }
        .error-container h1 { font-size: 72px; color: #ff4757; }
        .error-container p { font-size: 24px; color: #2f3542; margin-bottom: 30px; }
    </style>
</head>
<body>
    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />
    <div class="error-container">
        <h1>400</h1>
        <p>Bad Request. The server could not understand the request due to invalid syntax.</p>
        <a href="${pageContext.request.contextPath}/home" class="primary-btn">Return Home</a>
    </div>
    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />
</body>
</html>
