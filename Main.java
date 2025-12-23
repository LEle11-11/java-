import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

 class StudentManagementServer {

    // 内存数据库：存储学生数据
    private static final List<Student> students = new ArrayList<>();
    private static int nextId = 1;

    public static void main(String[] args) throws IOException {
        // 添加一些示例数据
        initializeSampleData();

        // 创建HTTP服务器，监听8080端口
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 设置API处理器
        server.createContext("/api/students", new StudentsHandler());
        server.createContext("/api/add", new AddStudentHandler());
        server.createContext("/api/update", new UpdateStudentHandler());
        server.createContext("/api/delete", new DeleteStudentHandler());
        server.createContext("/api/search", new SearchHandler());

        // 设置默认处理器（处理所有其他请求）
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        System.out.println("服务器启动在 http://localhost:8080");
        System.out.println("API接口：");
        System.out.println("  GET  /api/students - 获取所有学生");
        System.out.println("  POST /api/add      - 添加学生");
        System.out.println("  POST /api/update   - 更新学生");
        System.out.println("  POST /api/delete   - 删除学生");
        System.out.println("  GET  /api/search?q=关键词 - 搜索学生");
        System.out.println("访问 http://localhost:8080 使用网页界面");
        server.start();
    }

    // 学生类
    static class Student {
        int id;
        String studentId;
        String name;
        String gender;
        int age;
        String phone;
        String email;
        String major;

        Student(int id, String studentId, String name, String gender, int age, String phone, String email, String major) {
            this.id = id;
            this.studentId = studentId;
            this.name = name;
            this.gender = gender;
            this.age = age;
            this.phone = phone;
            this.email = email;
            this.major = major;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("id", id);
            map.put("studentId", studentId);
            map.put("name", name);
            map.put("gender", gender);
            map.put("age", age);
            map.put("phone", phone != null ? phone : "");
            map.put("email", email != null ? email : "");
            map.put("major", major);
            return map;
        }
    }

    // 初始化示例数据
    private static void initializeSampleData() {
        students.add(new Student(nextId++, "2023001", "张三", "男", 20, "13800138001", "zhangsan@example.com", "计算机科学"));
        students.add(new Student(nextId++, "2023002", "李四", "男", 21, "13800138002", "lisi@example.com", "软件工程"));
        students.add(new Student(nextId++, "2023003", "王五", "男", 22, "13800138003", "wangwu@example.com", "人工智能"));
        students.add(new Student(nextId++, "2023004", "赵六", "女", 20, "13800138004", "zhaoliu@example.com", "数据科学"));
        students.add(new Student(nextId++, "2023005", "钱七", "女", 21, "13800138005", "qianqi@example.com", "网络安全"));
    }

    // 静态文件处理器（现在直接返回HTML）
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            // 如果请求的是API路径，不处理
            if (path.startsWith("/api/")) {
                sendError(exchange, "API endpoint not found", 404);
                return;
            }

            // 默认返回主页面
            String html = getHTMLPage();
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.getBytes(StandardCharsets.UTF_8).length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html.getBytes(StandardCharsets.UTF_8));
            }
        }

        private String getHTMLPage() {
            return """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>学生信息管理系统</title>
                    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
                    <style>
                        * {
                            margin: 0;
                            padding: 0;
                            box-sizing: border-box;
                        }
                        
                        body {
                            font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                            min-height: 100vh;
                            display: flex;
                            justify-content: center;
                            align-items: center;
                            padding: 20px;
                        }
                        
                        .container {
                            background: white;
                            border-radius: 20px;
                            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                            width: 100%;
                            max-width: 1400px;
                            min-height: 800px;
                            overflow: hidden;
                        }
                        
                        .header {
                            background: linear-gradient(90deg, #4a6fa5, #6c5ce7);
                            color: white;
                            padding: 30px;
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                        }
                        
                        .header h1 {
                            font-size: 32px;
                            font-weight: 600;
                        }
                        
                        .header h1 i {
                            margin-right: 15px;
                            font-size: 36px;
                        }
                        
                        .stats {
                            display: flex;
                            align-items: center;
                            gap: 30px;
                        }
                        
                        .stats span {
                            font-size: 18px;
                            background: rgba(255,255,255,0.2);
                            padding: 10px 20px;
                            border-radius: 50px;
                        }
                        
                        .stats span i {
                            margin-right: 8px;
                        }
                        
                        .btn {
                            padding: 12px 24px;
                            border: none;
                            border-radius: 10px;
                            font-size: 16px;
                            font-weight: 600;
                            cursor: pointer;
                            transition: all 0.3s ease;
                            display: inline-flex;
                            align-items: center;
                            justify-content: center;
                            gap: 8px;
                        }
                        
                        .btn:hover {
                            transform: translateY(-2px);
                            box-shadow: 0 5px 15px rgba(0,0,0,0.2);
                        }
                        
                        .btn-primary {
                            background: linear-gradient(90deg, #ff7e5f, #feb47b);
                            color: white;
                        }
                        
                        .btn-secondary {
                            background: #6c757d;
                            color: white;
                        }
                        
                        .btn-danger {
                            background: linear-gradient(90deg, #ff416c, #ff4b2b);
                            color: white;
                        }
                        
                        .btn-edit {
                            background: #17a2b8;
                            color: white;
                            padding: 6px 12px;
                            font-size: 14px;
                        }
                        
                        .btn-delete {
                            background: #dc3545;
                            color: white;
                            padding: 6px 12px;
                            font-size: 14px;
                        }
                        
                        .search-container {
                            padding: 20px 30px;
                            background: #f8f9fa;
                            border-bottom: 1px solid #dee2e6;
                        }
                        
                        .search-box {
                            display: flex;
                            align-items: center;
                            background: white;
                            border-radius: 12px;
                            padding: 5px 20px;
                            box-shadow: 0 2px 10px rgba(0,0,0,0.08);
                        }
                        
                        .search-box i {
                            color: #6c757d;
                            font-size: 18px;
                            margin-right: 10px;
                        }
                        
                        .search-box input {
                            flex: 1;
                            border: none;
                            outline: none;
                            padding: 15px 10px;
                            font-size: 16px;
                            background: transparent;
                        }
                        
                        .content {
                            padding: 30px;
                        }
                        
                        .table-container {
                            overflow-x: auto;
                            border-radius: 12px;
                            box-shadow: 0 5px 15px rgba(0,0,0,0.08);
                        }
                        
                        #student-table {
                            width: 100%;
                            border-collapse: collapse;
                            min-width: 1000px;
                        }
                        
                        #student-table thead {
                            background: linear-gradient(90deg, #4a6fa5, #6c5ce7);
                            color: white;
                        }
                        
                        #student-table th {
                            padding: 20px;
                            text-align: left;
                            font-weight: 600;
                            font-size: 16px;
                            text-transform: uppercase;
                            letter-spacing: 1px;
                        }
                        
                        #student-table td {
                            padding: 18px 20px;
                            border-bottom: 1px solid #f1f1f1;
                            font-size: 15px;
                        }
                        
                        #student-table tbody tr {
                            transition: all 0.3s ease;
                        }
                        
                        #student-table tbody tr:hover {
                            background: #f8f9fa;
                            transform: translateY(-1px);
                            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                        }
                        
                        .action-buttons {
                            display: flex;
                            gap: 8px;
                        }
                        
                        .modal {
                            display: none;
                            position: fixed;
                            top: 0;
                            left: 0;
                            width: 100%;
                            height: 100%;
                            background: rgba(0,0,0,0.7);
                            z-index: 1000;
                            animation: fadeIn 0.3s ease;
                        }
                        
                        @keyframes fadeIn {
                            from { opacity: 0; }
                            to { opacity: 1; }
                        }
                        
                        .modal-content {
                            background: white;
                            margin: 50px auto;
                            width: 90%;
                            max-width: 800px;
                            border-radius: 20px;
                            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                            animation: slideIn 0.3s ease;
                        }
                        
                        @keyframes slideIn {
                            from {
                                transform: translateY(-50px);
                                opacity: 0;
                            }
                            to {
                                transform: translateY(0);
                                opacity: 1;
                            }
                        }
                        
                        .modal-header {
                            padding: 25px 30px;
                            border-bottom: 1px solid #dee2e6;
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                            background: linear-gradient(90deg, #4a6fa5, #6c5ce7);
                            color: white;
                            border-radius: 20px 20px 0 0;
                        }
                        
                        .modal-header h2 {
                            font-size: 24px;
                        }
                        
                        .close {
                            font-size: 36px;
                            cursor: pointer;
                            transition: color 0.3s;
                        }
                        
                        .close:hover {
                            color: #ff7e5f;
                        }
                        
                        .modal-body {
                            padding: 30px;
                        }
                        
                        .form-row {
                            display: flex;
                            gap: 20px;
                            margin-bottom: 20px;
                        }
                        
                        .form-group {
                            flex: 1;
                        }
                        
                        .form-group label {
                            display: block;
                            margin-bottom: 8px;
                            color: #495057;
                            font-weight: 600;
                            font-size: 15px;
                        }
                        
                        .form-group label i {
                            margin-right: 8px;
                            color: #6c5ce7;
                        }
                        
                        .form-group input,
                        .form-group select {
                            width: 100%;
                            padding: 15px;
                            border: 2px solid #e9ecef;
                            border-radius: 10px;
                            font-size: 16px;
                            transition: all 0.3s;
                            background: #f8f9fa;
                        }
                        
                        .form-group input:focus,
                        .form-group select:focus {
                            outline: none;
                            border-color: #6c5ce7;
                            box-shadow: 0 0 0 3px rgba(108, 92, 231, 0.1);
                            background: white;
                        }
                        
                        .form-actions {
                            display: flex;
                            justify-content: flex-end;
                            gap: 15px;
                            margin-top: 30px;
                            padding-top: 30px;
                            border-top: 1px solid #e9ecef;
                        }
                        
                        .small-modal {
                            max-width: 500px;
                        }
                        
                        #delete-message {
                            font-size: 18px;
                            text-align: center;
                            margin-bottom: 30px;
                            color: #495057;
                        }
                        
                        .loading {
                            text-align: center;
                            padding: 40px;
                            color: #6c757d;
                        }
                        
                        .loading i {
                            font-size: 40px;
                            color: #6c5ce7;
                            margin-bottom: 15px;
                        }
                        
                        .empty-state {
                            text-align: center;
                            padding: 60px;
                            color: #6c757d;
                        }
                        
                        .empty-state i {
                            font-size: 60px;
                            color: #dee2e6;
                            margin-bottom: 20px;
                        }
                        
                        .empty-state h3 {
                            font-size: 24px;
                            margin-bottom: 10px;
                            color: #495057;
                        }
                        
                        .gender-badge {
                            display: inline-block;
                            padding: 4px 12px;
                            border-radius: 20px;
                            font-size: 14px;
                            font-weight: 600;
                        }
                        
                        .gender-badge.male {
                            background: #e3f2fd;
                            color: #1976d2;
                        }
                        
                        .gender-badge.female {
                            background: #fce4ec;
                            color: #c2185b;
                        }
                        
                        .major-tag {
                            display: inline-block;
                            padding: 4px 12px;
                            background: #e8f5e9;
                            color: #2e7d32;
                            border-radius: 15px;
                            font-size: 14px;
                        }
                        
                        @media (max-width: 768px) {
                            .header {
                                flex-direction: column;
                                text-align: center;
                                gap: 20px;
                            }
                            
                            .stats {
                                flex-direction: column;
                                gap: 15px;
                            }
                            
                            .form-row {
                                flex-direction: column;
                                gap: 15px;
                            }
                            
                            .modal-content {
                                margin: 20px auto;
                                width: 95%;
                            }
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <header class="header">
                            <h1><i class="fas fa-user-graduate"></i> 学生信息管理系统</h1>
                            <div class="stats">
                                <span><i class="fas fa-users"></i> 学生总数: <span id="total-students">5</span></span>
                                <button class="btn btn-primary" onclick="showAddModal()">
                                    <i class="fas fa-plus"></i> 添加学生
                                </button>
                            </div>
                        </header>

                        <div class="search-container">
                            <div class="search-box">
                                <i class="fas fa-search"></i>
                                <input type="text" id="search-input" placeholder="搜索学生姓名、学号或专业...">
                                <button class="btn btn-secondary" onclick="clearSearch()">
                                    <i class="fas fa-times"></i> 清除
                                </button>
                            </div>
                        </div>

                        <div class="content">
                            <div class="table-container">
                                <table id="student-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>学号</th>
                                            <th>姓名</th>
                                            <th>性别</th>
                                            <th>年龄</th>
                                            <th>电话</th>
                                            <th>邮箱</th>
                                            <th>专业</th>
                                            <th>操作</th>
                                        </tr>
                                    </thead>
                                    <tbody id="student-table-body">
                                        <!-- 学生数据将动态加载到这里 -->
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                    <!-- 添加/编辑学生模态框 -->
                    <div id="student-modal" class="modal">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h2><span id="modal-title">添加学生</span></h2>
                                <span class="close" onclick="closeModal()">&times;</span>
                            </div>
                            <div class="modal-body">
                                <form id="student-form">
                                    <input type="hidden" id="student-id">
                                    
                                    <div class="form-row">
                                        <div class="form-group">
                                            <label for="student-id-input"><i class="fas fa-id-card"></i> 学号 *</label>
                                            <input type="text" id="student-id-input" required>
                                        </div>
                                        <div class="form-group">
                                            <label for="name"><i class="fas fa-user"></i> 姓名 *</label>
                                            <input type="text" id="name" required>
                                        </div>
                                    </div>
                                    
                                    <div class="form-row">
                                        <div class="form-group">
                                            <label for="gender"><i class="fas fa-venus-mars"></i> 性别 *</label>
                                            <select id="gender" required>
                                                <option value="男">男</option>
                                                <option value="女">女</option>
                                            </select>
                                        </div>
                                        <div class="form-group">
                                            <label for="age"><i class="fas fa-birthday-cake"></i> 年龄 *</label>
                                            <input type="number" id="age" min="10" max="50" required>
                                        </div>
                                    </div>
                                    
                                    <div class="form-row">
                                        <div class="form-group">
                                            <label for="phone"><i class="fas fa-phone"></i> 电话</label>
                                            <input type="tel" id="phone">
                                        </div>
                                        <div class="form-group">
                                            <label for="email"><i class="fas fa-envelope"></i> 邮箱</label>
                                            <input type="email" id="email">
                                        </div>
                                    </div>
                                    
                                    <div class="form-group">
                                        <label for="major"><i class="fas fa-graduation-cap"></i> 专业 *</label>
                                        <input type="text" id="major" required>
                                    </div>
                                    
                                    <div class="form-actions">
                                        <button type="button" class="btn btn-secondary" onclick="closeModal()">
                                            <i class="fas fa-times"></i> 取消
                                        </button>
                                        <button type="submit" class="btn btn-primary">
                                            <i class="fas fa-save"></i> 保存
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>

                    <!-- 删除确认模态框 -->
                    <div id="delete-modal" class="modal">
                        <div class="modal-content small-modal">
                            <div class="modal-header">
                                <h2><i class="fas fa-exclamation-triangle"></i> 确认删除</h2>
                            </div>
                            <div class="modal-body">
                                <p id="delete-message">确定要删除这个学生吗？此操作不可撤销。</p>
                                <div class="form-actions">
                                    <button type="button" class="btn btn-secondary" onclick="closeDeleteModal()">
                                        <i class="fas fa-times"></i> 取消
                                    </button>
                                    <button type="button" class="btn btn-danger" onclick="confirmDelete()">
                                        <i class="fas fa-trash"></i> 删除
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <script>
                        // API基础URL
                        const API_BASE_URL = 'http://localhost:8080/api';
                        
                        // 全局变量
                        let currentEditingId = null;
                        let studentToDeleteId = null;
                        
                        // DOM加载完成后执行
                        document.addEventListener('DOMContentLoaded', function() {
                            loadStudents();
                            setupForm();
                            setupSearch();
                        });
                        
                        // 加载学生列表
                        async function loadStudents() {
                            const tbody = document.getElementById('student-table-body');
                            tbody.innerHTML = `
                                <tr>
                                    <td colspan="9" class="loading">
                                        <i class="fas fa-spinner fa-spin"></i>
                                        <p>正在加载学生数据...</p>
                                    </td>
                                </tr>
                            `;
                            
                            try {
                                const response = await fetch(API_BASE_URL + '/students');
                                if (!response.ok) throw new Error('HTTP ' + response.status);
                                const students = await response.json();
                                
                                if (students.length === 0) {
                                    showEmptyState();
                                    return;
                                }
                                
                                renderStudents(students);
                            } catch (error) {
                                showError('加载学生数据失败: ' + error.message);
                            }
                        }
                        
                        // 渲染学生列表
                        function renderStudents(students) {
                            const tbody = document.getElementById('student-table-body');
                            const totalElement = document.getElementById('total-students');
                            
                            tbody.innerHTML = '';
                            totalElement.textContent = students.length;
                            
                            students.forEach(student => {
                                const row = document.createElement('tr');
                                row.innerHTML = `
                                    <td>${student.id}</td>
                                    <td>${student.studentId}</td>
                                    <td><strong>${student.name}</strong></td>
                                    <td><span class="gender-badge ${student.gender === '男' ? 'male' : 'female'}">
                                        ${student.gender === '男' ? '♂' : '♀'} ${student.gender}
                                    </span></td>
                                    <td>${student.age}</td>
                                    <td>${student.phone || '-'}</td>
                                    <td>${student.email || '-'}</td>
                                    <td><span class="major-tag">${student.major}</span></td>
                                    <td>
                                        <div class="action-buttons">
                                            <button class="btn btn-edit" onclick="editStudent(${student.id})">
                                                <i class="fas fa-edit"></i> 编辑
                                            </button>
                                            <button class="btn btn-delete" onclick="showDeleteModal(${student.id}, '${student.name}')">
                                                <i class="fas fa-trash"></i> 删除
                                            </button>
                                        </div>
                                    </td>
                                `;
                                tbody.appendChild(row);
                            });
                        }
                        
                        // 显示空状态
                        function showEmptyState() {
                            const tbody = document.getElementById('student-table-body');
                            tbody.innerHTML = `
                                <tr>
                                    <td colspan="9" class="empty-state">
                                        <i class="fas fa-user-slash"></i>
                                        <h3>暂无学生数据</h3>
                                        <p>点击右上角的"添加学生"按钮开始添加学生信息</p>
                                    </td>
                                </tr>
                            `;
                        }
                        
                        // 显示错误信息
                        function showError(message) {
                            const tbody = document.getElementById('student-table-body');
                            tbody.innerHTML = `
                                <tr>
                                    <td colspan="9" class="loading">
                                        <i class="fas fa-exclamation-triangle"></i>
                                        <p style="color: #dc3545;">${message}</p>
                                        <button class="btn btn-primary" onclick="loadStudents()" style="margin-top: 15px;">
                                            <i class="fas fa-redo"></i> 重试
                                        </button>
                                    </td>
                                </tr>
                            `;
                        }
                        
                        // 设置表单提交事件
                        function setupForm() {
                            const form = document.getElementById('student-form');
                            form.addEventListener('submit', async function(e) {
                                e.preventDefault();
                                await saveStudent();
                            });
                        }
                        
                        // 设置搜索事件
                        function setupSearch() {
                            const searchInput = document.getElementById('search-input');
                            let searchTimeout;
                            
                            searchInput.addEventListener('input', function() {
                                clearTimeout(searchTimeout);
                                searchTimeout = setTimeout(() => {
                                    searchStudents(this.value);
                                }, 500);
                            });
                        }
                        
                        // 搜索学生
                        async function searchStudents(keyword) {
                            try {
                                const response = await fetch(API_BASE_URL + '/search?q=' + encodeURIComponent(keyword));
                                if (!response.ok) throw new Error('HTTP ' + response.status);
                                const students = await response.json();
                                renderStudents(students);
                            } catch (error) {
                                console.error('搜索失败:', error);
                            }
                        }
                        
                        // 清除搜索
                        function clearSearch() {
                            document.getElementById('search-input').value = '';
                            loadStudents();
                        }
                        
                        // 显示添加学生模态框
                        function showAddModal() {
                            currentEditingId = null;
                            document.getElementById('modal-title').textContent = '添加学生';
                            document.getElementById('student-id-input').value = '';
                            document.getElementById('name').value = '';
                            document.getElementById('gender').value = '男';
                            document.getElementById('age').value = '';
                            document.getElementById('phone').value = '';
                            document.getElementById('email').value = '';
                            document.getElementById('major').value = '';
                            document.getElementById('student-id').value = '';
                            document.getElementById('student-modal').style.display = 'block';
                        }
                        
                        // 编辑学生
                        async function editStudent(id) {
                            try {
                                const response = await fetch(API_BASE_URL + '/students');
                                if (!response.ok) throw new Error('HTTP ' + response.status);
                                const students = await response.json();
                                const student = students.find(s => s.id === id);
                                
                                if (student) {
                                    currentEditingId = id;
                                    document.getElementById('modal-title').textContent = '编辑学生';
                                    document.getElementById('student-id-input').value = student.studentId;
                                    document.getElementById('name').value = student.name;
                                    document.getElementById('gender').value = student.gender;
                                    document.getElementById('age').value = student.age;
                                    document.getElementById('phone').value = student.phone || '';
                                    document.getElementById('email').value = student.email || '';
                                    document.getElementById('major').value = student.major;
                                    document.getElementById('student-id').value = student.id;
                                    document.getElementById('student-modal').style.display = 'block';
                                }
                            } catch (error) {
                                alert('获取学生信息失败: ' + error.message);
                            }
                        }
                        
                        // 保存学生（添加或更新）
                        async function saveStudent() {
                            const studentData = {
                                studentId: document.getElementById('student-id-input').value,
                                name: document.getElementById('name').value,
                                gender: document.getElementById('gender').value,
                                age: parseInt(document.getElementById('age').value),
                                phone: document.getElementById('phone').value,
                                email: document.getElementById('email').value,
                                major: document.getElementById('major').value
                            };
                            
                            if (currentEditingId) {
                                studentData.id = currentEditingId;
                            }
                            
                            try {
                                const url = currentEditingId ? API_BASE_URL + '/update' : API_BASE_URL + '/add';
                                const response = await fetch(url, {
                                    method: 'POST',
                                    headers: {
                                        'Content-Type': 'application/json',
                                    },
                                    body: JSON.stringify(studentData)
                                });
                                
                                const result = await response.json();
                                
                                if (result.success) {
                                    alert(result.message);
                                    closeModal();
                                    loadStudents();
                                } else {
                                    alert('操作失败: ' + result.message);
                                }
                            } catch (error) {
                                alert('保存失败: ' + error.message);
                            }
                        }
                        
                        // 显示删除确认模态框
                        function showDeleteModal(id, name) {
                            studentToDeleteId = id;
                            document.getElementById('delete-message').textContent = '确定要删除学生 "' + name + '" 吗？此操作不可撤销。';
                            document.getElementById('delete-modal').style.display = 'block';
                        }
                        
                        // 确认删除
                        async function confirmDelete() {
                            if (!studentToDeleteId) return;
                            
                            try {
                                const response = await fetch(API_BASE_URL + '/delete', {
                                    method: 'POST',
                                    headers: {
                                        'Content-Type': 'application/json',
                                    },
                                    body: JSON.stringify({ id: studentToDeleteId })
                                });
                                
                                const result = await response.json();
                                
                                if (result.success) {
                                    alert(result.message);
                                    closeDeleteModal();
                                    loadStudents();
                                } else {
                                    alert('删除失败: ' + result.message);
                                }
                            } catch (error) {
                                alert('删除失败: ' + error.message);
                            }
                        }
                        
                        // 关闭模态框
                        function closeModal() {
                            document.getElementById('student-modal').style.display = 'none';
                        }
                        
                        function closeDeleteModal() {
                            document.getElementById('delete-modal').style.display = 'none';
                            studentToDeleteId = null;
                        }
                        
                        // 点击模态框外部关闭
                        window.onclick = function(event) {
                            const modal = document.getElementById('student-modal');
                            const deleteModal = document.getElementById('delete-modal');
                            
                            if (event.target === modal) {
                                closeModal();
                            }
                            if (event.target === deleteModal) {
                                closeDeleteModal();
                            }
                        }
                    </script>
                </body>
                </html>
                """;
        }

        private void sendError(HttpExchange exchange, String message, int code) throws IOException {
            String response = "{\"error\": \"" + message + "\"}";
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(code, response.getBytes(StandardCharsets.UTF_8).length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    // API处理器基类
    abstract static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            try {
                handleRequest(exchange);
            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange, "服务器错误: " + e.getMessage(), 500);
            }
        }

        protected abstract void handleRequest(HttpExchange exchange) throws IOException;

        protected void sendJsonResponse(HttpExchange exchange, Object data, int statusCode) throws IOException {
            String response = toJson(data);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes(StandardCharsets.UTF_8));
            }
        }

        protected void sendError(HttpExchange exchange, String message, int code) throws IOException {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", message);
            sendJsonResponse(exchange, response, code);
        }

        protected void sendSuccess(HttpExchange exchange, String message) throws IOException {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", message);
            sendJsonResponse(exchange, response, 200);
        }

        protected String toJson(Object obj) {
            if (obj instanceof List) {
                List<?> list = (List<?>) obj;
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (list.get(i) instanceof Student) {
                        sb.append(toJson(((Student) list.get(i)).toMap()));
                    } else if (list.get(i) instanceof Map) {
                        sb.append(toJson(list.get(i)));
                    }
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("]");
                return sb.toString();
            } else if (obj instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) obj;
                StringBuilder sb = new StringBuilder("{");
                int i = 0;
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    sb.append("\"").append(entry.getKey()).append("\":");
                    Object value = entry.getValue();
                    if (value instanceof String) {
                        sb.append("\"").append(escapeJson(value.toString())).append("\"");
                    } else if (value instanceof Number || value instanceof Boolean) {
                        sb.append(value);
                    } else if (value == null) {
                        sb.append("null");
                    } else {
                        sb.append("\"").append(escapeJson(value.toString())).append("\"");
                    }
                    if (++i < map.size()) sb.append(",");
                }
                sb.append("}");
                return sb.toString();
            }
            return "{}";
        }

        private String escapeJson(String str) {
            return str.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
        }

        protected String getRequestBody(HttpExchange exchange) throws IOException {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                StringBuilder requestBody = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    requestBody.append(line);
                }
                return requestBody.toString();
            }
        }
    }

    // 获取所有学生的处理器
    static class StudentsHandler extends ApiHandler {
        @Override
        protected void handleRequest(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, students, 200);
            } else {
                sendError(exchange, "不支持的请求方法", 405);
            }
        }
    }

    // 添加学生的处理器
    static class AddStudentHandler extends ApiHandler {
        @Override
        protected void handleRequest(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String requestBody = getRequestBody(exchange);
                Map<String, String> data = parseFormData(requestBody);

                String studentId = data.get("studentId");
                String name = data.get("name");
                String gender = data.get("gender");
                String ageStr = data.get("age");
                String phone = data.get("phone");
                String email = data.get("email");
                String major = data.get("major");

                // 验证必填字段
                if (studentId == null || studentId.isEmpty() ||
                        name == null || name.isEmpty() ||
                        gender == null || gender.isEmpty() ||
                        ageStr == null || ageStr.isEmpty() ||
                        major == null || major.isEmpty()) {
                    sendError(exchange, "所有带*的字段都是必填项", 400);
                    return;
                }

                int age;
                try {
                    age = Integer.parseInt(ageStr);
                } catch (NumberFormatException e) {
                    sendError(exchange, "年龄必须是数字", 400);
                    return;
                }

                // 检查学号是否已存在
                synchronized (students) {
                    for (Student student : students) {
                        if (student.studentId.equals(studentId)) {
                            sendError(exchange, "学号已存在", 400);
                            return;
                        }
                    }

                    Student newStudent = new Student(nextId++, studentId, name, gender, age, phone, email, major);
                    students.add(newStudent);
                    sendSuccess(exchange, "学生添加成功");
                }
            } else {
                sendError(exchange, "不支持的请求方法", 405);
            }
        }
    }

    // 更新学生的处理器
    static class UpdateStudentHandler extends ApiHandler {
        @Override
        protected void handleRequest(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String requestBody = getRequestBody(exchange);
                Map<String, String> data = parseFormData(requestBody);

                String idStr = data.get("id");
                String studentId = data.get("studentId");
                String name = data.get("name");
                String gender = data.get("gender");
                String ageStr = data.get("age");
                String phone = data.get("phone");
                String email = data.get("email");
                String major = data.get("major");

                if (idStr == null || idStr.isEmpty()) {
                    sendError(exchange, "学生ID不能为空", 400);
                    return;
                }

                int id;
                try {
                    id = Integer.parseInt(idStr);
                } catch (NumberFormatException e) {
                    sendError(exchange, "无效的学生ID", 400);
                    return;
                }

                int age;
                try {
                    age = Integer.parseInt(ageStr);
                } catch (NumberFormatException e) {
                    sendError(exchange, "年龄必须是数字", 400);
                    return;
                }

                synchronized (students) {
                    Student studentToUpdate = null;
                    for (Student student : students) {
                        if (student.id == id) {
                            studentToUpdate = student;
                            break;
                        }
                    }

                    if (studentToUpdate == null) {
                        sendError(exchange, "学生不存在", 404);
                        return;
                    }

                    // 检查学号是否与其他学生重复
                    if (!studentToUpdate.studentId.equals(studentId)) {
                        for (Student student : students) {
                            if (student.id != id && student.studentId.equals(studentId)) {
                                sendError(exchange, "学号已存在", 400);
                                return;
                            }
                        }
                    }

                    // 更新学生信息
                    studentToUpdate.studentId = studentId;
                    studentToUpdate.name = name;
                    studentToUpdate.gender = gender;
                    studentToUpdate.age = age;
                    studentToUpdate.phone = phone;
                    studentToUpdate.email = email;
                    studentToUpdate.major = major;

                    sendSuccess(exchange, "学生信息更新成功");
                }
            } else {
                sendError(exchange, "不支持的请求方法", 405);
            }
        }
    }

    // 删除学生的处理器
    static class DeleteStudentHandler extends ApiHandler {
        @Override
        protected void handleRequest(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String requestBody = getRequestBody(exchange);
                Map<String, String> data = parseFormData(requestBody);

                String idStr = data.get("id");
                if (idStr == null || idStr.isEmpty()) {
                    sendError(exchange, "学生ID不能为空", 400);
                    return;
                }

                int id;
                try {
                    id = Integer.parseInt(idStr);
                } catch (NumberFormatException e) {
                    sendError(exchange, "无效的学生ID", 400);
                    return;
                }

                synchronized (students) {
                    boolean removed = students.removeIf(student -> student.id == id);
                    if (removed) {
                        sendSuccess(exchange, "学生删除成功");
                    } else {
                        sendError(exchange, "学生不存在", 404);
                    }
                }
            } else {
                sendError(exchange, "不支持的请求方法", 405);
            }
        }
    }

    // 搜索学生的处理器
    static class SearchHandler extends ApiHandler {
        @Override
        protected void handleRequest(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                String keyword = "";
                if (query != null && query.contains("q=")) {
                    keyword = query.substring(query.indexOf("q=") + 2);
                    if (keyword.contains("&")) {
                        keyword = keyword.substring(0, keyword.indexOf("&"));
                    }
                    keyword = java.net.URLDecoder.decode(keyword, StandardCharsets.UTF_8);
                }

                List<Student> result = new ArrayList<>();
                synchronized (students) {
                    for (Student student : students) {
                        if (student.name.contains(keyword) ||
                                student.studentId.contains(keyword) ||
                                student.major.contains(keyword) ||
                                (student.phone != null && student.phone.contains(keyword)) ||
                                (student.email != null && student.email.contains(keyword))) {
                            result.add(student);
                        }
                    }
                }

                sendJsonResponse(exchange, result, 200);
            } else {
                sendError(exchange, "不支持的请求方法", 405);
            }
        }
    }

    // 解析表单数据
    private static Map<String, String> parseFormData(String formData) {
        Map<String, String> map = new HashMap<>();
        if (formData.startsWith("{")) {
            // JSON格式
            formData = formData.substring(1, formData.length() - 1);
            String[] pairs = formData.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split(":", 2);
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "");
                    String value = keyValue[1].trim().replace("\"", "");
                    map.put(key, value);
                }
            }
        }
        return map;
    }
}