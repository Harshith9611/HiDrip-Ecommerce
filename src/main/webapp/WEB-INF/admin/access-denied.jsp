<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Access Denied - Restricted Area</title>
    <!-- GLOBAL CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <style>
        .denied-body {
            background: #0b0f19;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: 'Inter', system-ui, -apple-system, sans-serif;
            color: #f3f4f6;
            margin: 0;
        }
        .denied-container {
            text-align: center;
            max-width: 500px;
            padding: 40px;
            background: #111827;
            border: 1px solid rgba(239, 68, 68, 0.2);
            border-radius: 24px;
            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.5), 
                        0 0 50px rgba(239, 68, 68, 0.05);
        }
        .denied-icon {
            font-size: 64px;
            color: #ef4444;
            margin-bottom: 20px;
            filter: drop-shadow(0 0 10px rgba(239, 68, 68, 0.3));
        }
        .denied-container h1 {
            font-size: 28px;
            margin: 0 0 15px 0;
            font-weight: 800;
            color: #ffffff;
        }
        .denied-container p {
            font-size: 15px;
            color: #9ca3af;
            line-height: 1.6;
            margin: 0 0 30px 0;
        }
        .action-buttons {
            display: flex;
            gap: 15px;
            justify-content: center;
        }
        .btn {
            padding: 12px 24px;
            border-radius: 12px;
            font-size: 14px;
            font-weight: 700;
            text-decoration: none;
            transition: all 0.3s ease;
            cursor: pointer;
        }
        .btn-primary {
            background: #6C4DF6;
            color: #ffffff;
            box-shadow: 0 4px 12px rgba(108, 77, 246, 0.2);
        }
        .btn-primary:hover {
            background: #5b3ce3;
            transform: translateY(-1px);
        }
        .btn-outline {
            background: transparent;
            color: #9ca3af;
            border: 1px solid rgba(255, 255, 255, 0.15);
        }
        .btn-outline:hover {
            color: #ffffff;
            border-color: rgba(255, 255, 255, 0.3);
            background: rgba(255, 255, 255, 0.05);
        }
    </style>
</head>
<body class="denied-body">
    <div class="denied-container">
        <i class="fa-solid fa-triangle-exclamation denied-icon"></i>
        <h1>Access Denied</h1>
        <p>You do not have the required administrator privileges to access this area. If you believe this is an error, please contact your systems administrator or log in with an administrator account.</p>
        <div class="action-buttons">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-outline">
                <i class="fa-solid fa-house"></i> Home Page
            </a>
            <a href="${pageContext.request.contextPath}/admin/login" class="btn btn-primary">
                <i class="fa-solid fa-lock"></i> Admin Login
            </a>
        </div>
    </div>
</body>
</html>
