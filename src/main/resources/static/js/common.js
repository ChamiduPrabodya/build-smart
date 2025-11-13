// Common JavaScript functions for BuildSmart application
const API_BASE = 'http://localhost:8080';

// Store current user data
let currentUser = null;

// Check if user is authenticated
async function checkAuthentication() {
    try {
        const response = await fetch(`${API_BASE}/api/user/profile`, {
            credentials: 'include',
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json'
            }
        });
        return response.ok;
    } catch (error) {
        return false;
    }
}

// Load user profile data
async function loadUserProfile() {
    try {
        // First check if user is authenticated
        const isAuthenticated = await checkAuthentication();
        if (!isAuthenticated) {
            console.log('User not authenticated, redirecting to login');
            if (!window.location.pathname.includes('login.html')) {
                window.location.href = '/login.html';
            }
            return null;
        }

        const response = await fetch(`${API_BASE}/api/user/profile`, {
            credentials: 'include', // Include cookies for session
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json'
            }
        });
        if (!response.ok) {
            throw new Error(`Failed to load user profile: ${response.status} ${response.statusText}`);
        }
        const user = await response.json();
        console.log('Loaded user profile:', user); // Debug log
        
        // Store current user data
        currentUser = user;
        
        // Update navigation
        const userNameElement = document.getElementById('userName');
        if (userNameElement) {
            userNameElement.textContent = user.fullName || user.username;
        }
        
        // Update navigation based on role
        updateNavigationForRole(user.role?.name);
        
        return user;
    } catch (error) {
        console.error('Error loading user profile:', error);
        
        // Check if it's an authentication error
        if (error.message.includes('401') || error.message.includes('Unauthorized')) {
            console.log('User not authenticated');
            // If we're not on the login page, redirect to login
            if (!window.location.pathname.includes('login.html')) {
                console.log('Redirecting to login page...');
                window.location.href = '/login.html';
                return null;
            }
        }
        
        const userNameElement = document.getElementById('userName');
        if (userNameElement) {
            userNameElement.textContent = 'User';
        }
        return null;
    }
}

// Update navigation based on user role
function updateNavigationForRole(roleName) {
    const navItems = document.querySelectorAll('.nav-item');
    
    // Hide all navigation items first
    navItems.forEach(item => {
        const link = item.querySelector('a');
        if (link && link.getAttribute('href') && link.getAttribute('href').includes('.html')) {
            item.style.display = 'none';
        }
    });
    
            // Show relevant navigation items based on role
            switch (roleName) {
                case 'ROLE_IT':
                    // IT Admin can only access user management
                    showNavItem('user-management.html');
                    break;
                case 'ROLE_ADMIN':
                    // Admin can only access admin module
                    showNavItem('admin.html');
                    break;
                case 'ROLE_FINANCE':
                    // Finance can only access finance module
                    showNavItem('finance.html');
                    break;
                case 'ROLE_PM':
                    // Project Manager can access projects
                    showNavItem('projects.html');
                    break;
                case 'ROLE_HR':
                    // HR can access employees
                    showNavItem('employees.html');
                    break;
                case 'ROLE_SITE':
                    // Site Manager can access site management
                    showNavItem('site-manager.html');
                    break;
                default:
                    // Default: show only profile
                    break;
            }
}

// Helper function to show navigation item
function showNavItem(href) {
    const navItem = document.querySelector(`.nav-item a[href="${href}"]`)?.closest('.nav-item');
    if (navItem) {
        navItem.style.display = 'block';
    }
}

// Logout function
function logout() {
    if (confirm('Are you sure you want to logout?')) {
        window.location.href = '/logout';
    }
}

// Show alert function
function showAlert(message, type) {
    // Create alert element
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;
    
    // Add to page
    document.body.appendChild(alertDiv);
    
    // Auto remove after 5 seconds
    setTimeout(() => {
        if (alertDiv.parentNode) {
            alertDiv.parentNode.removeChild(alertDiv);
        }
    }, 5000);
}

// Initialize common functionality
document.addEventListener('DOMContentLoaded', function() {
    // Only try to load profile if we're not on the login page
    if (!window.location.pathname.includes('login.html')) {
        // Add a small delay to ensure session is established
        setTimeout(() => {
            loadUserProfile();
        }, 500);
    }
});
