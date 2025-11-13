// API URLs for BuildSmart integrated system
const MATERIALS_API = "http://localhost:8080/api/materials";
const DELIVERIES_API = "http://localhost:8080/api/deliveries";
const SAFETY_API = "http://localhost:8080/api/safety";
const EMPLOYEES_API = "http://localhost:8080/employees";

// Cache for employees
let employeesCache = [];

// Current active tab
let currentTab = 'materials';

// ===============================
// USER PROFILE FUNCTIONALITY
// ===============================
// Note: User profile functions are now in common.js

// ===============================
// TAB SWITCHING FUNCTIONALITY
// ===============================
function switchTab(tabName) {
    currentTab = tabName;
    
    // Load data for the active tab
    if (tabName === 'materials') renderMaterialsTable();
    else if (tabName === 'deliveries') renderDeliveriesTable();
    else if (tabName === 'safety') renderSafetyTable();
}

// ===============================
// SUMMARY COUNTERS
// ===============================
async function updateSummaryCounters() {
    try {
        // Update materials count
        const materialsRes = await fetch(MATERIALS_API);
        const materials = await materialsRes.json();
        document.getElementById('materialsCount').textContent = materials.length || 0;
        
        // Update deliveries count
        const deliveriesRes = await fetch(DELIVERIES_API);
        const deliveries = await deliveriesRes.json();
        document.getElementById('deliveriesCount').textContent = deliveries.length || 0;
        
        // Update safety count
        const safetyRes = await fetch(SAFETY_API);
        const safetyRecords = await safetyRes.json();
        document.getElementById('safetyCount').textContent = safetyRecords.length || 0;
    } catch (error) {
        console.error('Error updating summary counters:', error);
    }
}

// ===============================
// MATERIALS FUNCTIONALITY
// ===============================

// ✅ Render Materials Table
async function renderMaterialsTable() {
  try {
    const res = await fetch(MATERIALS_API);
    const materials = await res.json();

    const table = document.getElementById("materialsTable");
    table.innerHTML = "";
    
    if (materials.length === 0) {
      table.innerHTML = '<tr><td colspan="7" class="text-center text-muted">No materials found</td></tr>';
      return;
    }
    
    materials.forEach(m => {
      table.innerHTML += `
        <tr>
          <td>${m.id}</td>
          <td><strong>${m.name}</strong></td>
          <td><span class="badge bg-info">${m.category}</span></td>
          <td>${m.quantity}</td>
          <td>${m.unit}</td>
          <td>${m.supplier}</td>
          <td>
            <button class="btn btn-sm btn-outline-primary me-1" onclick="editMaterial(${m.id})">
              <i class="bi bi-pencil"></i>
            </button>
            <button class="btn btn-sm btn-outline-danger" onclick="deleteMaterial(${m.id})">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>`;
    });
    
    // Update summary counter
    updateSummaryCounters();
  } catch (error) {
    console.error('Error loading materials:', error);
    table.innerHTML = '<tr><td colspan="7" class="text-center text-danger">Error loading materials</td></tr>';
  }
}

// ✅ Show Materials Add Form
function showMaterialAddForm() {
  document.getElementById("materialsAddForm").style.display = "block";
}

// ✅ Add Material
async function addMaterial() {
  // Validate form before submitting
  if (!validateMaterialsForm()) {
    alert("Please fix the validation errors before submitting.");
    return;
  }

  const name = document.getElementById("materialName").value;
  const category = document.getElementById("materialCategory").value;
  const quantity = document.getElementById("materialQuantity").value;
  const unit = document.getElementById("materialUnit").value;
  const supplier = document.getElementById("materialSupplier").value;

  const payload = { name, category, quantity: parseInt(quantity), unit, supplier };

  try {
    const res = await fetch(MATERIALS_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      renderMaterialsTable();
      cancelMaterialAdd();
      alert("Material added successfully!");
    } else {
      const error = await res.text();
      alert("Error adding material: " + error);
    }
  } catch (error) {
    alert("Error adding material: " + error.message);
  }
}

// ✅ Cancel Materials Add
function cancelMaterialAdd() {
  document.getElementById("materialsAddForm").style.display = "none";
  document.getElementById("materialName").value = "";
  document.getElementById("materialCategory").value = "";
  document.getElementById("materialQuantity").value = "";
  document.getElementById("materialUnit").value = "";
  document.getElementById("materialSupplier").value = "";
}

// ✅ Delete Material
async function deleteMaterial(id) {
  if (confirm('Are you sure you want to delete this material?')) {
    try {
      await fetch(`${MATERIALS_API}/${id}`, { method: "DELETE" });
      renderMaterialsTable();
      alert("Material deleted successfully!");
    } catch (error) {
      alert("Error deleting material: " + error.message);
    }
  }
}

// ✅ Edit Material (load into form)
async function editMaterial(id) {
  try {
    const res = await fetch(`${MATERIALS_API}/${id}`);
    const material = await res.json();

    document.getElementById("materialEditId").value = material.id;
    document.getElementById("materialEditName").value = material.name;
    document.getElementById("materialEditCategory").value = material.category;
    document.getElementById("materialEditQuantity").value = material.quantity;
    document.getElementById("materialEditUnit").value = material.unit;
    document.getElementById("materialEditSupplier").value = material.supplier;

    document.getElementById("materialsEditForm").style.display = "block";
  } catch (error) {
    alert("Error loading material: " + error.message);
  }
}

// ✅ Update Material
async function updateMaterial() {
  // Validate form before submitting
  if (!validateMaterialsEditForm()) {
    alert("Please fix the validation errors before submitting.");
    return;
  }

  const id = document.getElementById("materialEditId").value;
  const name = document.getElementById("materialEditName").value;
  const category = document.getElementById("materialEditCategory").value;
  const quantity = document.getElementById("materialEditQuantity").value;
  const unit = document.getElementById("materialEditUnit").value;
  const supplier = document.getElementById("materialEditSupplier").value;

  const payload = { name, category, quantity: parseInt(quantity), unit, supplier };

  try {
    const res = await fetch(`${MATERIALS_API}/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      renderMaterialsTable();
      cancelMaterialEdit();
      alert("Material updated successfully!");
    } else {
      const error = await res.text();
      alert("Error updating material: " + error);
    }
  } catch (error) {
    alert("Error updating material: " + error.message);
  }
}

// ✅ Cancel Materials Edit
function cancelMaterialEdit() {
  document.getElementById("materialsEditForm").style.display = "none";
}

// ===============================
// DELIVERIES FUNCTIONALITY
// ===============================

// ✅ Render Deliveries Table
async function renderDeliveriesTable() {
  try {
    const res = await fetch(DELIVERIES_API);
    const deliveries = await res.json();

    const table = document.getElementById("deliveriesTable");
    table.innerHTML = "";
    
    if (deliveries.length === 0) {
      table.innerHTML = '<tr><td colspan="6" class="text-center text-muted">No deliveries found</td></tr>';
      return;
    }
    
    deliveries.forEach(d => {
      const statusClass = getStatusBadgeClass(d.status);
      table.innerHTML += `
        <tr>
          <td>${d.id}</td>
          <td><strong>${d.item}</strong></td>
          <td>${d.quantity}</td>
          <td>${formatDate(d.date)}</td>
          <td><span class="badge ${statusClass}">${d.status}</span></td>
          <td>
            <button class="btn btn-sm btn-outline-primary me-1" onclick="editDelivery(${d.id})">
              <i class="bi bi-pencil"></i>
            </button>
            <button class="btn btn-sm btn-outline-danger" onclick="deleteDelivery(${d.id})">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>`;
    });
    
    // Update summary counter
    updateSummaryCounters();
  } catch (error) {
    console.error('Error loading deliveries:', error);
    table.innerHTML = '<tr><td colspan="6" class="text-center text-danger">Error loading deliveries</td></tr>';
  }
}

// ✅ Show Deliveries Add Form
function showDeliveryAddForm() {
  document.getElementById("deliveriesAddForm").style.display = "block";
}

// ✅ Add Delivery
async function addDelivery() {
  // Validate form before submitting
  if (!validateDeliveriesForm()) {
    alert("Please fix the validation errors before submitting.");
    return;
  }

  const item = document.getElementById("deliveryItem").value;
  const qty = document.getElementById("deliveryQty").value;
  const date = document.getElementById("deliveryDate").value;
  const status = document.getElementById("deliveryStatus").value;

  const payload = { item, quantity: parseInt(qty), date, status };

  try {
    const res = await fetch(DELIVERIES_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      renderDeliveriesTable();
      cancelDeliveryAdd();
      alert("Delivery added successfully!");
    } else {
      const error = await res.text();
      alert("Error adding delivery: " + error);
    }
  } catch (error) {
    alert("Error adding delivery: " + error.message);
  }
}

// ✅ Cancel Deliveries Add
function cancelDeliveryAdd() {
  document.getElementById("deliveriesAddForm").style.display = "none";
  document.getElementById("deliveryItem").value = "";
  document.getElementById("deliveryQty").value = "";
  document.getElementById("deliveryDate").value = "";
  document.getElementById("deliveryStatus").value = "";
}

// ✅ Delete Delivery
async function deleteDelivery(id) {
  if (confirm('Are you sure you want to delete this delivery?')) {
    try {
      await fetch(`${DELIVERIES_API}/${id}`, { method: "DELETE" });
      renderDeliveriesTable();
      alert("Delivery deleted successfully!");
    } catch (error) {
      alert("Error deleting delivery: " + error.message);
    }
  }
}

// ✅ Edit Delivery (load into form)
async function editDelivery(id) {
  try {
    const res = await fetch(`${DELIVERIES_API}/${id}`);
    const delivery = await res.json();

    document.getElementById("deliveryEditId").value = delivery.id;
    document.getElementById("deliveryEditItem").value = delivery.item;
    document.getElementById("deliveryEditQty").value = delivery.quantity;
    document.getElementById("deliveryEditDate").value = delivery.date;
    document.getElementById("deliveryEditStatus").value = delivery.status;

    document.getElementById("deliveriesEditForm").style.display = "block";
  } catch (error) {
    alert("Error loading delivery: " + error.message);
  }
}

// ✅ Update Delivery
async function updateDelivery() {
  // Validate form before submitting
  if (!validateDeliveriesEditForm()) {
    alert("Please fix the validation errors before submitting.");
    return;
  }

  const id = document.getElementById("deliveryEditId").value;
  const item = document.getElementById("deliveryEditItem").value;
  const qty = document.getElementById("deliveryEditQty").value;
  const date = document.getElementById("deliveryEditDate").value;
  const status = document.getElementById("deliveryEditStatus").value;

  const payload = { item, quantity: parseInt(qty), date, status };

  try {
    const res = await fetch(`${DELIVERIES_API}/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      renderDeliveriesTable();
      cancelDeliveryEdit();
      alert("Delivery updated successfully!");
    } else {
      const error = await res.text();
      alert("Error updating delivery: " + error);
    }
  } catch (error) {
    alert("Error updating delivery: " + error.message);
  }
}

// ✅ Cancel Deliveries Edit
function cancelDeliveryEdit() {
  document.getElementById("deliveriesEditForm").style.display = "none";
}

// ===============================
// SAFETY FUNCTIONALITY
// ===============================

// ✅ Render Safety Table
async function renderSafetyTable() {
  try {
    const res = await fetch(SAFETY_API);
    const safetyRecords = await res.json();

    const table = document.getElementById("safetyTable");
    table.innerHTML = "";
    
    if (safetyRecords.length === 0) {
      table.innerHTML = '<tr><td colspan="8" class="text-center text-muted">No safety records found</td></tr>';
      return;
    }
    
    safetyRecords.forEach(s => {
      const typeClass = getTypeBadgeClass(s.type);
      const statusClass = getStatusBadgeClass(s.status);
      const employeeId = s.employee ? s.employee.employeeId : (s.employeeIdString || 'N/A');
      const employeeName = s.employee ? s.employee.fullName : 'N/A';
      
      table.innerHTML += `
        <tr>
          <td>${s.id}</td>
          <td><span class="badge ${typeClass}">${s.type}</span></td>
          <td>${formatDate(s.date)}</td>
          <td><span class="badge ${statusClass}">${s.status}</span></td>
          <td><span class="badge bg-info">${employeeId}</span></td>
          <td>${employeeName}</td>
          <td class="description-cell">${s.description.substring(0, 100)}${s.description.length > 100 ? '...' : ''}</td>
          <td>
            <button class="btn btn-sm btn-outline-primary me-1" onclick="editSafety(${s.id})">
              <i class="bi bi-pencil"></i>
            </button>
            <button class="btn btn-sm btn-outline-danger" onclick="deleteSafety(${s.id})">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>`;
    });
    
    // Update summary counter
    updateSummaryCounters();
  } catch (error) {
    console.error('Error loading safety records:', error);
    table.innerHTML = '<tr><td colspan="8" class="text-center text-danger">Error loading safety records</td></tr>';
  }
}

// ✅ Show Safety Add Form
async function showSafetyAddForm() {
    try {
        // Fetch employees if not already cached
        if (employeesCache.length === 0) {
            const response = await fetch(EMPLOYEES_API);
            if (!response.ok) throw new Error('Failed to fetch employees');
            employeesCache = await response.json();
        }
        
        // Populate employee dropdown
        const employeeSelect = document.getElementById('safetyEmployeeId');
        employeeSelect.innerHTML = '<option value="">Select Employee (Optional)</option>';
        
        employeesCache.forEach(employee => {
            const option = document.createElement('option');
            option.value = employee.id;
            option.textContent = `${employee.employeeId} - ${employee.fullName}`;
            employeeSelect.appendChild(option);
        });
        
        document.getElementById('safetyAddForm').style.display = 'block';
        document.getElementById('safetyTable').style.display = 'none';
    } catch (error) {
        console.error('Error fetching employees:', error);
        alert('Failed to load employee list. Please try again.');
    }
}

// ✅ Add Safety
async function addSafety() {
    const type = document.getElementById('safetyType').value;
    const date = document.getElementById('safetyDate').value;
    const status = document.getElementById('safetyStatus').value;
    const employeeId = document.getElementById('safetyEmployeeId').value;
    const description = document.getElementById('safetyDescription').value;

    if (!type || !date || !status || !description) {
        alert('Please fill in all required fields');
        return;
    }

    // Create payload with employee object if employeeId is selected
    const payload = { 
        type, 
        date, 
        status, 
        description,
        employee: employeeId ? { id: employeeId } : null
    };

    fetch(SAFETY_API, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload)
    })
    .then(response => {
        if (!response.ok) throw new Error('Failed to add safety record');
        return response.json();
    })
    .then(() => {
        alert('Safety record added successfully');
        cancelSafetyAdd();
        renderSafetyTable();
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Failed to add safety record: ' + error.message);
    });
}

// ✅ Cancel Safety Add
function cancelSafetyAdd() {
  document.getElementById("safetyAddForm").style.display = "none";
  document.getElementById("safetyType").value = "";
  document.getElementById("safetyDate").value = "";
  document.getElementById("safetyStatus").value = "";
  document.getElementById("safetyDescription").value = "";
}

// ✅ Delete Safety
async function deleteSafety(id) {
  if (confirm('Are you sure you want to delete this safety record?')) {
    try {
      await fetch(`${SAFETY_API}/${id}`, { method: "DELETE" });
      renderSafetyTable();
      alert("Safety record deleted successfully!");
    } catch (error) {
      alert("Error deleting safety record: " + error.message);
    }
  }
}

// ✅ Edit Safety (load into form)
async function editSafety(id) {
    try {
        // Fetch safety record
        const safetyResponse = await fetch(`${SAFETY_API}/${id}`);
        if (!safetyResponse.ok) throw new Error('Failed to load safety record');
        const safety = await safetyResponse.json();
        
        // Fetch employees if not already cached
        if (employeesCache.length === 0) {
            const employeesResponse = await fetch(EMPLOYEES_API);
            if (!employeesResponse.ok) throw new Error('Failed to fetch employees');
            employeesCache = await employeesResponse.json();
        }
        
        // Populate employee dropdown
        const employeeSelect = document.getElementById('safetyEditEmployeeId');
        employeeSelect.innerHTML = '<option value="">Select Employee (Optional)</option>';
        
        employeesCache.forEach(employee => {
            const option = document.createElement('option');
            option.value = employee.id;
            option.textContent = `${employee.employeeId} - ${employee.fullName}`;
            if (safety.employee && safety.employee.id === employee.id) {
                option.selected = true;
            }
            employeeSelect.appendChild(option);
        });
        
        // Set form values
        document.getElementById('safetyEditId').value = safety.id;
        document.getElementById('safetyEditType').value = safety.type;
        document.getElementById('safetyEditDate').value = safety.date;
        document.getElementById('safetyEditStatus').value = safety.status;
        document.getElementById('safetyEditDescription').value = safety.description;

        document.getElementById('safetyEditForm').style.display = 'block';
        document.getElementById('safetyTable').style.display = 'none';
    } catch (error) {
        console.error('Error:', error);
        alert('Failed to load safety record: ' + error.message);
    }
}

// ✅ Update Safety
async function updateSafety() {
    const id = document.getElementById('safetyEditId').value;
    const type = document.getElementById('safetyEditType').value;
    const date = document.getElementById('safetyEditDate').value;
    const status = document.getElementById('safetyEditStatus').value;
    const employeeId = document.getElementById('safetyEditEmployeeId').value;
    const description = document.getElementById('safetyEditDescription').value;

    if (!type || !date || !status || !description) {
        alert('Please fill in all required fields');
        return;
    }

    // Create payload with employee object if employeeId is selected
    const payload = { 
        type, 
        date, 
        status, 
        description,
        employee: employeeId ? { id: employeeId } : null
    };

    fetch(`${SAFETY_API}/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload)
    })
    .then(response => {
        if (!response.ok) throw new Error('Failed to update safety record');
        return response.json();
    })
    .then(() => {
        alert('Safety record updated successfully');
        cancelSafetyEdit();
        renderSafetyTable();
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Failed to update safety record: ' + error.message);
    });
}

// ✅ Cancel Safety Edit
function cancelSafetyEdit() {
  document.getElementById("safetyEditForm").style.display = "none";
}

// ===============================
// UTILITY FUNCTIONS
// ===============================

function formatDate(dateString) {
    if (!dateString) return '';
    try {
        return new Date(dateString).toLocaleDateString('en-US');
    } catch (error) {
        return dateString;
    }
}

function getStatusBadgeClass(status) {
    switch (status?.toLowerCase()) {
        case 'pending': return 'bg-warning';
        case 'in transit': return 'bg-info';
        case 'delivered': return 'bg-success';
        case 'cancelled': return 'bg-danger';
        case 'open': return 'bg-danger';
        case 'in progress': return 'bg-warning';
        case 'closed': return 'bg-secondary';
        case 'resolved': return 'bg-success';
        default: return 'bg-secondary';
    }
}

function getTypeBadgeClass(type) {
    switch (type?.toLowerCase()) {
        case 'inspection': return 'bg-info';
        case 'incident': return 'bg-danger';
        case 'training': return 'bg-success';
        case 'audit': return 'bg-primary';
        default: return 'bg-secondary';
    }
}

// ===============================
// INITIALIZATION
// ===============================

// Load initial data when page loads
document.addEventListener('DOMContentLoaded', function() {
    // Load materials by default (first tab)
    renderMaterialsTable();
    
    // Update summary counters
    updateSummaryCounters();
    
    // Add Bootstrap tab event listeners
    const tabButtons = document.querySelectorAll('[data-bs-toggle="pill"]');
    tabButtons.forEach(button => {
        button.addEventListener('shown.bs.tab', function(event) {
            const target = event.target.getAttribute('data-bs-target');
            if (target === '#materials') {
                renderMaterialsTable();
            } else if (target === '#deliveries') {
                renderDeliveriesTable();
            } else if (target === '#safety') {
                renderSafetyTable();
            }
        });
    });
});

// ===============================
// VALIDATION FUNCTIONS
// ===============================

/**
 * Initialize validation for all admin forms
 */
function initializeValidation() {
    // Add validation to materials forms
    addMaterialsValidation();
    
    // Add validation to deliveries forms
    addDeliveriesValidation();
    
    // Add validation to safety forms
    addSafetyValidation();
}

/**
 * Add validation to materials forms
 */
function addMaterialsValidation() {
    // Material name validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'materialName' || e.target.id === 'materialEditName') {
            validateMaterialName(e.target);
        }
    });
    
    // Material category validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'materialCategory' || e.target.id === 'materialEditCategory') {
            validateMaterialCategory(e.target);
        }
    });
    
    // Material quantity validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'materialQuantity' || e.target.id === 'materialEditQuantity') {
            validateMaterialQuantity(e.target);
        }
    });
    
    // Material unit validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'materialUnit' || e.target.id === 'materialEditUnit') {
            validateMaterialUnit(e.target);
        }
    });
    
    // Material supplier validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'materialSupplier' || e.target.id === 'materialEditSupplier') {
            validateMaterialSupplier(e.target);
        }
    });
}

/**
 * Validate material name
 */
function validateMaterialName(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Material name is required');
        return false;
    }
    
    if (value.length < 2) {
        showValidationError(inputElement, errorId, 'Material name must be at least 2 characters long');
        return false;
    }
    
    if (value.length > 100) {
        showValidationError(inputElement, errorId, 'Material name must be less than 100 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate material category
 */
function validateMaterialCategory(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Category is required');
        return false;
    }
    
    if (value.length < 2) {
        showValidationError(inputElement, errorId, 'Category must be at least 2 characters long');
        return false;
    }
    
    if (value.length > 50) {
        showValidationError(inputElement, errorId, 'Category must be less than 50 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate material quantity
 */
function validateMaterialQuantity(inputElement) {
    const value = parseFloat(inputElement.value);
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!inputElement.value || inputElement.value.trim() === '') {
        showValidationError(inputElement, errorId, 'Quantity is required');
        return false;
    }
    
    if (isNaN(value)) {
        showValidationError(inputElement, errorId, 'Please enter a valid number');
        return false;
    }
    
    if (value <= 0) {
        showValidationError(inputElement, errorId, 'Quantity must be greater than 0');
        return false;
    }
    
    if (value > 1000000) {
        showValidationError(inputElement, errorId, 'Quantity cannot exceed 1,000,000');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate material unit
 */
function validateMaterialUnit(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Unit is required');
        return false;
    }
    
    if (value.length < 1) {
        showValidationError(inputElement, errorId, 'Unit must be at least 1 character long');
        return false;
    }
    
    if (value.length > 20) {
        showValidationError(inputElement, errorId, 'Unit must be less than 20 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate material supplier
 */
function validateMaterialSupplier(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Supplier is required');
        return false;
    }
    
    if (value.length < 2) {
        showValidationError(inputElement, errorId, 'Supplier name must be at least 2 characters long');
        return false;
    }
    
    if (value.length > 100) {
        showValidationError(inputElement, errorId, 'Supplier name must be less than 100 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Add validation to deliveries forms
 */
function addDeliveriesValidation() {
    // Delivery item validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'deliveryItem' || e.target.id === 'deliveryEditItem') {
            validateDeliveryItem(e.target);
        }
    });
    
    // Delivery quantity validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'deliveryQty' || e.target.id === 'deliveryEditQty') {
            validateDeliveryQuantity(e.target);
        }
    });
    
    // Delivery date validation
    document.addEventListener('change', function(e) {
        if (e.target.id === 'deliveryDate' || e.target.id === 'deliveryEditDate') {
            validateDeliveryDate(e.target);
        }
    });
    
    // Delivery status validation
    document.addEventListener('change', function(e) {
        if (e.target.id === 'deliveryStatus' || e.target.id === 'deliveryEditStatus') {
            validateDeliveryStatus(e.target);
        }
    });
}

/**
 * Validate delivery item
 */
function validateDeliveryItem(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Item name is required');
        return false;
    }
    
    if (value.length < 2) {
        showValidationError(inputElement, errorId, 'Item name must be at least 2 characters long');
        return false;
    }
    
    if (value.length > 100) {
        showValidationError(inputElement, errorId, 'Item name must be less than 100 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate delivery quantity
 */
function validateDeliveryQuantity(inputElement) {
    const value = parseInt(inputElement.value);
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!inputElement.value || inputElement.value.trim() === '') {
        showValidationError(inputElement, errorId, 'Quantity is required');
        return false;
    }
    
    if (isNaN(value)) {
        showValidationError(inputElement, errorId, 'Please enter a valid number');
        return false;
    }
    
    if (value <= 0) {
        showValidationError(inputElement, errorId, 'Quantity must be greater than 0');
        return false;
    }
    
    if (value > 100000) {
        showValidationError(inputElement, errorId, 'Quantity cannot exceed 100,000');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate delivery date
 */
function validateDeliveryDate(inputElement) {
    const value = inputElement.value;
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Delivery date is required');
        return false;
    }
    
    const deliveryDate = new Date(value);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    
    if (deliveryDate < today) {
        showValidationError(inputElement, errorId, 'Delivery date cannot be in the past');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate delivery status
 */
function validateDeliveryStatus(inputElement) {
    const value = inputElement.value;
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Status is required');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Add validation to safety forms
 */
function addSafetyValidation() {
    // Safety type validation
    document.addEventListener('change', function(e) {
        if (e.target.id === 'safetyType' || e.target.id === 'safetyEditType') {
            validateSafetyType(e.target);
        }
    });
    
    // Safety date validation
    document.addEventListener('change', function(e) {
        if (e.target.id === 'safetyDate' || e.target.id === 'safetyEditDate') {
            validateSafetyDate(e.target);
        }
    });
    
    // Safety status validation
    document.addEventListener('change', function(e) {
        if (e.target.id === 'safetyStatus' || e.target.id === 'safetyEditStatus') {
            validateSafetyStatus(e.target);
        }
    });
    
    // Safety employee ID validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'safetyEmployeeId' || e.target.id === 'safetyEditEmployeeId') {
            validateSafetyEmployeeId(e.target);
        }
    });
    
    // Safety description validation
    document.addEventListener('input', function(e) {
        if (e.target.id === 'safetyDescription' || e.target.id === 'safetyEditDescription') {
            validateSafetyDescription(e.target);
        }
    });
}

/**
 * Validate safety type
 */
function validateSafetyType(inputElement) {
    const value = inputElement.value;
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Type is required');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate safety date
 */
function validateSafetyDate(inputElement) {
    const value = inputElement.value;
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Date is required');
        return false;
    }
    
    const safetyDate = new Date(value);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    
    if (safetyDate > today) {
        showValidationError(inputElement, errorId, 'Safety date cannot be in the future');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate safety status
 */
function validateSafetyStatus(inputElement) {
    const value = inputElement.value;
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Status is required');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate safety employee ID
 */
function validateSafetyEmployeeId(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (value && value.length > 20) {
        showValidationError(inputElement, errorId, 'Employee ID must be less than 20 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Validate safety description
 */
function validateSafetyDescription(inputElement) {
    const value = inputElement.value.trim();
    const errorId = inputElement.id + '-error';
    
    removeValidationError(errorId);
    
    if (!value) {
        showValidationError(inputElement, errorId, 'Description is required');
        return false;
    }
    
    if (value.length < 10) {
        showValidationError(inputElement, errorId, 'Description must be at least 10 characters long');
        return false;
    }
    
    if (value.length > 500) {
        showValidationError(inputElement, errorId, 'Description must be less than 500 characters');
        return false;
    }
    
    inputElement.classList.remove('is-invalid');
    inputElement.classList.add('is-valid');
    return true;
}

/**
 * Show validation error
 */
function showValidationError(inputElement, errorId, message) {
    inputElement.classList.remove('is-valid');
    inputElement.classList.add('is-invalid');
    
    // Create error message element if it doesn't exist
    let errorElement = document.getElementById(errorId);
    if (!errorElement) {
        errorElement = document.createElement('div');
        errorElement.id = errorId;
        errorElement.className = 'invalid-feedback';
        inputElement.parentNode.appendChild(errorElement);
    }
    
    errorElement.textContent = message;
}

/**
 * Remove validation error
 */
function removeValidationError(errorId) {
    const errorElement = document.getElementById(errorId);
    if (errorElement) {
        errorElement.remove();
    }
}

/**
 * Validate materials form
 */
function validateMaterialsForm() {
    let isValid = true;
    
    const nameField = document.getElementById('materialName');
    const categoryField = document.getElementById('materialCategory');
    const quantityField = document.getElementById('materialQuantity');
    const unitField = document.getElementById('materialUnit');
    const supplierField = document.getElementById('materialSupplier');
    
    if (nameField && !validateMaterialName(nameField)) isValid = false;
    if (categoryField && !validateMaterialCategory(categoryField)) isValid = false;
    if (quantityField && !validateMaterialQuantity(quantityField)) isValid = false;
    if (unitField && !validateMaterialUnit(unitField)) isValid = false;
    if (supplierField && !validateMaterialSupplier(supplierField)) isValid = false;
    
    return isValid;
}

/**
 * Validate materials edit form
 */
function validateMaterialsEditForm() {
    let isValid = true;
    
    const nameField = document.getElementById('materialEditName');
    const categoryField = document.getElementById('materialEditCategory');
    const quantityField = document.getElementById('materialEditQuantity');
    const unitField = document.getElementById('materialEditUnit');
    const supplierField = document.getElementById('materialEditSupplier');
    
    if (nameField && !validateMaterialName(nameField)) isValid = false;
    if (categoryField && !validateMaterialCategory(categoryField)) isValid = false;
    if (quantityField && !validateMaterialQuantity(quantityField)) isValid = false;
    if (unitField && !validateMaterialUnit(unitField)) isValid = false;
    if (supplierField && !validateMaterialSupplier(supplierField)) isValid = false;
    
    return isValid;
}

/**
 * Validate deliveries form
 */
function validateDeliveriesForm() {
    let isValid = true;
    
    const itemField = document.getElementById('deliveryItem');
    const qtyField = document.getElementById('deliveryQty');
    const dateField = document.getElementById('deliveryDate');
    const statusField = document.getElementById('deliveryStatus');
    
    if (itemField && !validateDeliveryItem(itemField)) isValid = false;
    if (qtyField && !validateDeliveryQuantity(qtyField)) isValid = false;
    if (dateField && !validateDeliveryDate(dateField)) isValid = false;
    if (statusField && !validateDeliveryStatus(statusField)) isValid = false;
    
    return isValid;
}

/**
 * Validate deliveries edit form
 */
function validateDeliveriesEditForm() {
    let isValid = true;
    
    const itemField = document.getElementById('deliveryEditItem');
    const qtyField = document.getElementById('deliveryEditQty');
    const dateField = document.getElementById('deliveryEditDate');
    const statusField = document.getElementById('deliveryEditStatus');
    
    if (itemField && !validateDeliveryItem(itemField)) isValid = false;
    if (qtyField && !validateDeliveryQuantity(qtyField)) isValid = false;
    if (dateField && !validateDeliveryDate(dateField)) isValid = false;
    if (statusField && !validateDeliveryStatus(statusField)) isValid = false;
    
    return isValid;
}

/**
 * Validate safety form
 */
function validateSafetyForm() {
    let isValid = true;
    
    const typeField = document.getElementById('safetyType');
    const dateField = document.getElementById('safetyDate');
    const statusField = document.getElementById('safetyStatus');
    const employeeIdField = document.getElementById('safetyEmployeeId');
    const descriptionField = document.getElementById('safetyDescription');
    
    if (typeField && !validateSafetyType(typeField)) isValid = false;
    if (dateField && !validateSafetyDate(dateField)) isValid = false;
    if (statusField && !validateSafetyStatus(statusField)) isValid = false;
    if (employeeIdField && !validateSafetyEmployeeId(employeeIdField)) isValid = false;
    if (descriptionField && !validateSafetyDescription(descriptionField)) isValid = false;
    
    return isValid;
}

/**
 * Validate safety edit form
 */
function validateSafetyEditForm() {
    let isValid = true;
    
    const typeField = document.getElementById('safetyEditType');
    const dateField = document.getElementById('safetyEditDate');
    const statusField = document.getElementById('safetyEditStatus');
    const employeeIdField = document.getElementById('safetyEditEmployeeId');
    const descriptionField = document.getElementById('safetyEditDescription');
    
    if (typeField && !validateSafetyType(typeField)) isValid = false;
    if (dateField && !validateSafetyDate(dateField)) isValid = false;
    if (statusField && !validateSafetyStatus(statusField)) isValid = false;
    if (employeeIdField && !validateSafetyEmployeeId(employeeIdField)) isValid = false;
    if (descriptionField && !validateSafetyDescription(descriptionField)) isValid = false;
    
    return isValid;
}

// Initialize validation when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeValidation();
});