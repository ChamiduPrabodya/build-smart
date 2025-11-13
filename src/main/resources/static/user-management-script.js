// User Management JavaScript
let users = [];
let roles = [];

// Load data on page load
document.addEventListener('DOMContentLoaded', function() {
    loadUsers();
    loadRoles();
    updateSummary();
});

// Load users from API
async function loadUsers() {
    try {
        const response = await fetch('/api/admin/users');
        if (response.ok) {
            users = await response.json();
            displayUsers();
            updateSummary();
        } else {
            console.error('Failed to load users');
            showError('Failed to load users');
        }
    } catch (error) {
        console.error('Error loading users:', error);
        showError('Error loading users');
    }
}

// Load roles from API
async function loadRoles() {
    try {
        const response = await fetch('/api/admin/users/roles');
        if (response.ok) {
            roles = await response.json();
            populateRoleSelects();
        } else {
            console.error('Failed to load roles');
        }
    } catch (error) {
        console.error('Error loading roles:', error);
    }
}

// Populate role select elements
function populateRoleSelects() {
    const userRoleSelect = document.getElementById('userRole');
    const userEditRoleSelect = document.getElementById('userEditRole');
    
    // Clear existing options
    userRoleSelect.innerHTML = '<option value="">Select Role</option>';
    userEditRoleSelect.innerHTML = '<option value="">Select Role</option>';
    
    roles.forEach(role => {
        const option1 = new Option(role.description || role.name, role.id);
        const option2 = new Option(role.description || role.name, role.id);
        userRoleSelect.add(option1);
        userEditRoleSelect.add(option2);
    });
}

// Display users in table
function displayUsers() {
    const tbody = document.getElementById('usersTable');
    if (users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted">No users found</td></tr>';
        return;
    }
    
    tbody.innerHTML = users.map(user => `
        <tr>
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>${user.fullName || '-'}</td>
            <td>${user.email || '-'}</td>
            <td>${user.phone || '-'}</td>
            <td><span class="badge bg-primary role-badge">${user.roleName || 'No Role'}</span></td>
            <td><span class="badge ${user.active ? 'bg-success' : 'bg-danger'}">${user.active ? 'Active' : 'Inactive'}</span></td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editUser(${user.id})">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteUser(${user.id})">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

// Update summary statistics
function updateSummary() {
    document.getElementById('totalUsers').textContent = users.length;
    document.getElementById('activeUsers').textContent = users.filter(u => u.active).length;
    document.getElementById('totalRoles').textContent = roles.length;
    // For now, set recent activity to 0 - can be enhanced later
    document.getElementById('recentActivity').textContent = '0';
}

// Show add user form
function showUserAddForm() {
    document.getElementById('userAddForm').style.display = 'block';
    document.getElementById('userEditForm').style.display = 'none';
    clearUserForm();
}

// Show edit user form
function editUser(userId) {
    const user = users.find(u => u.id === userId);
    if (!user) return;
    
    document.getElementById('userEditForm').style.display = 'block';
    document.getElementById('userAddForm').style.display = 'none';
    
    // Populate form
    document.getElementById('userEditId').value = user.id;
    document.getElementById('userEditUsername').value = user.username;
    document.getElementById('userEditFullName').value = user.fullName || '';
    document.getElementById('userEditEmail').value = user.email || '';
    document.getElementById('userEditPhone').value = user.phone || '';
    document.getElementById('userEditPassword').value = '';
    document.getElementById('userEditRole').value = user.roleId || '';
}

// Cancel add user
function cancelUserAdd() {
    document.getElementById('userAddForm').style.display = 'none';
    clearUserForm();
}

// Cancel edit user
function cancelUserEdit() {
    document.getElementById('userEditForm').style.display = 'none';
    clearUserForm();
}

// Clear user form
function clearUserForm() {
    document.getElementById('userUsername').value = '';
    document.getElementById('userFullName').value = '';
    document.getElementById('userEmail').value = '';
    document.getElementById('userPhone').value = '';
    document.getElementById('userPassword').value = '';
    document.getElementById('userRole').value = '';
}

// Add new user
async function addUser() {
    const userData = {
        username: document.getElementById('userUsername').value,
        fullName: document.getElementById('userFullName').value,
        email: document.getElementById('userEmail').value,
        phone: document.getElementById('userPhone').value,
        password: document.getElementById('userPassword').value,
        roleId: parseInt(document.getElementById('userRole').value),
        active: true
    };
    
    // Basic validation
    if (!userData.username || !userData.fullName || !userData.email || !userData.password || !userData.roleId) {
        showError('Please fill in all required fields');
        return;
    }
    
    try {
        const response = await fetch('/api/admin/users', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(userData)
        });
        
        if (response.ok) {
            showSuccess('User created successfully');
            loadUsers();
            cancelUserAdd();
        } else {
            const error = await response.text();
            showError('Failed to create user: ' + error);
        }
    } catch (error) {
        console.error('Error creating user:', error);
        showError('Error creating user');
    }
}

// Update user
async function updateUser() {
    const userId = document.getElementById('userEditId').value;
    const userData = {
        username: document.getElementById('userEditUsername').value,
        fullName: document.getElementById('userEditFullName').value,
        email: document.getElementById('userEditEmail').value,
        phone: document.getElementById('userEditPhone').value,
        password: document.getElementById('userEditPassword').value,
        roleId: parseInt(document.getElementById('userEditRole').value),
        active: true
    };
    
    // Basic validation
    if (!userData.username || !userData.fullName || !userData.email || !userData.roleId) {
        showError('Please fill in all required fields');
        return;
    }
    
    try {
        const response = await fetch(`/api/admin/users/${userId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(userData)
        });
        
        if (response.ok) {
            showSuccess('User updated successfully');
            loadUsers();
            cancelUserEdit();
        } else {
            const error = await response.text();
            showError('Failed to update user: ' + error);
        }
    } catch (error) {
        console.error('Error updating user:', error);
        showError('Error updating user');
    }
}

// Delete user
async function deleteUser(userId) {
    if (!confirm('Are you sure you want to delete this user?')) {
        return;
    }
    
    try {
        const response = await fetch(`/api/admin/users/${userId}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            showSuccess('User deleted successfully');
            loadUsers();
        } else {
            const error = await response.text();
            showError('Failed to delete user: ' + error);
        }
    } catch (error) {
        console.error('Error deleting user:', error);
        showError('Error deleting user');
    }
}

// Show success message
function showSuccess(message) {
    // Create a simple alert for now - can be enhanced with a proper notification system
    alert('Success: ' + message);
}

// Show error message
function showError(message) {
    // Create a simple alert for now - can be enhanced with a proper notification system
    alert('Error: ' + message);
}

// Logout function
function logout() {
    if (confirm('Are you sure you want to logout?')) {
        window.location.href = '/logout';
    }
}
