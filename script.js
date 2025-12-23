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
        const response = await fetch(`${API_BASE_URL}/students`);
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
        const response = await fetch(`${API_BASE_URL}/search?q=${encodeURIComponent(keyword)}`);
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
        const response = await fetch(`${API_BASE_URL}/students`);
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
        const url = currentEditingId ? `${API_BASE_URL}/update` : `${API_BASE_URL}/add`;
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
    document.getElementById('delete-message').textContent = `确定要删除学生 "${name}" 吗？此操作不可撤销。`;
    document.getElementById('delete-modal').style.display = 'block';
}

// 确认删除
async function confirmDelete() {
    if (!studentToDeleteId) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/delete`, {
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

// 添加一些CSS样式到HTML头部
document.head.insertAdjacentHTML('beforeend', `
    <style>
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
    </style>
`);