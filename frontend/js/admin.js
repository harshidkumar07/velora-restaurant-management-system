const loginForm = document.getElementById("admin-login-form");

// Admin login
if (loginForm) {
  const loginMessage = document.getElementById("login-message");
  const loginButton = loginForm.querySelector('button[type="submit"]');

  loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    loginMessage.textContent = "";
    loginButton.disabled = true;
    loginButton.textContent = "Signing In...";

    const credentials = {
      username: document.getElementById("username").value.trim(),
      password: document.getElementById("password").value,
    };

    try {
      await apiRequest("/admin/login", {
        method: "POST",
        body: JSON.stringify(credentials),
      });

      window.location.href = "dashboard.html";
    } catch (error) {
      loginMessage.textContent = error.message || "Login failed.";
    } finally {
      loginButton.disabled = false;
      loginButton.textContent = "Sign In";
    }
  });
}

// Admin dashboard
const menuContainer = document.getElementById("menu-management");

if (menuContainer) {
  const categoryContainer = document.getElementById("category-management");
  const reservationContainer = document.getElementById(
    "reservation-management",
  );
  const enquiryContainer = document.getElementById("enquiry-management");
  const tableContainer = document.getElementById("table-management");
  const dashboardMessage = document.getElementById("dashboard-message");

  const categoryForm = document.getElementById("category-form");
  const menuForm = document.getElementById("menu-item-form");
  const tableForm = document.getElementById("table-form");

  let categories = [];
  let menuItems = [];
  let reservations = [];
  let enquiries = [];
  let tables = [];

  function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, (character) => {
      const entities = {
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;",
      };

      return entities[character];
    });
  }

  function showMessage(message, isError = false) {
    dashboardMessage.textContent = message;
    dashboardMessage.style.color = isError ? "#e6a0a0" : "var(--color-gold)";
  }

  async function request(endpoint, options = {}) {
    try {
      return await apiRequest(endpoint, options);
    } catch (error) {
      if (
        error.message.toLowerCase().includes("unauthorized") ||
        error.message.includes("401")
      ) {
        window.location.href = "login.html";
      }

      throw error;
    }
  }

  async function loadDashboard() {
    try {
      await request("/admin/me");

      const results = await Promise.all([
        request("/menu/categories"),
        request("/menu/items"),
        request("/reservations"),
        request("/enquiries"),
        request("/tables"),
      ]);

      [categories, menuItems, reservations, enquiries, tables] = results;

      document.getElementById("menu-count").textContent = menuItems.length;
      document.getElementById("reservation-count").textContent =
        reservations.length;
      document.getElementById("enquiry-count").textContent = enquiries.length;

      renderCategories();
      renderMenu();
      renderTables();
      renderReservations();
      renderEnquiries();
      updateCategoryOptions();
    } catch (error) {
      showMessage(error.message || "Unable to load dashboard.", true);
      console.error(error);
    }
  }

  // Categories

  function renderCategories() {
    if (!categories.length) {
      categoryContainer.innerHTML =
        '<p class="dashboard-loading">No categories available.</p>';
      return;
    }

    categoryContainer.innerHTML = `
      <div class="admin-table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Description</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${categories
              .map(
                (category) => `
              <tr>
                <td>${escapeHTML(category.name)}</td>
                <td>${escapeHTML(category.description || "—")}</td>
                <td>${category.active ? "Active" : "Inactive"}</td>
                <td>
                  <div class="admin-row-actions">
                    <button class="admin-small-btn"
                      data-action="edit-category"
                      data-id="${category.id}">Edit</button>
                    <button class="admin-small-btn admin-delete-btn"
                      data-action="delete-category"
                      data-id="${category.id}">Delete</button>
                  </div>
                </td>
              </tr>
            `,
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  function updateCategoryOptions() {
    const select = document.getElementById("menu-category");
    const selectedValue = select.value;

    select.innerHTML = `
      <option value="">Select category</option>
      ${categories
        .filter((category) => category.active)
        .map(
          (category) => `
        <option value="${category.id}">
          ${escapeHTML(category.name)}
        </option>
      `,
        )
        .join("")}
    `;

    if (
      categories.some(
        (category) => category.active && String(category.id) === selectedValue,
      )
    ) {
      select.value = selectedValue;
    }
  }

  document.getElementById("add-category-btn").addEventListener("click", () => {
    categoryForm.reset();
    document.getElementById("category-id").value = "";
    document.getElementById("category-form-title").textContent = "Add Category";
    document.getElementById("category-active").checked = true;
    categoryForm.hidden = false;
  });

  document
    .getElementById("cancel-category-btn")
    .addEventListener("click", () => {
      categoryForm.hidden = true;
      categoryForm.reset();
    });

  categoryForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const id = document.getElementById("category-id").value;

    const category = {
      name: document.getElementById("category-name").value.trim(),
      description: document.getElementById("category-description").value.trim(),
      active: document.getElementById("category-active").checked,
    };

    try {
      await request(id ? `/menu/categories/${id}` : "/menu/categories", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(category),
      });

      categoryForm.hidden = true;
      categoryForm.reset();

      showMessage("Category saved successfully.");
      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to save category.", true);
    }
  });

  categoryContainer.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;

    const id = Number(button.dataset.id);
    const category = categories.find((item) => item.id === id);

    if (!category) return;

    if (button.dataset.action === "edit-category") {
      document.getElementById("category-id").value = category.id;
      document.getElementById("category-name").value = category.name;
      document.getElementById("category-description").value =
        category.description || "";
      document.getElementById("category-active").checked = category.active;

      document.getElementById("category-form-title").textContent =
        "Edit Category";

      categoryForm.hidden = false;
      categoryForm.scrollIntoView({ behavior: "smooth" });
    }

    if (button.dataset.action === "delete-category") {
      if (!confirm(`Delete category "${category.name}"?`)) return;

      try {
        await request(`/menu/categories/${id}`, { method: "DELETE" });
        showMessage("Category deleted successfully.");
        await loadDashboard();
      } catch (error) {
        showMessage(error.message || "Unable to delete category.", true);
      }
    }
  });

  // Menu items

  function renderMenu() {
    if (!menuItems.length) {
      menuContainer.innerHTML =
        '<p class="dashboard-loading">No menu items available.</p>';
      return;
    }

    menuContainer.innerHTML = `
      <div class="admin-table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Category</th>
              <th>Price</th>
              <th>Availability</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${menuItems
              .map(
                (item) => `
              <tr>
                <td>${escapeHTML(item.name)}</td>
                <td>${escapeHTML(item.category?.name || "—")}</td>
                <td>₹${Number(item.price).toFixed(2)}</td>
                <td>${item.available ? "Available" : "Unavailable"}</td>
                <td>
                  <div class="admin-row-actions">
                    <button class="admin-small-btn"
                      data-action="edit-menu"
                      data-id="${item.id}">Edit</button>
                    <button class="admin-small-btn admin-delete-btn"
                      data-action="delete-menu"
                      data-id="${item.id}">Delete</button>
                  </div>
                </td>
              </tr>
            `,
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  document.getElementById("add-menu-btn").addEventListener("click", () => {
    if (!categories.some((category) => category.active)) {
      showMessage("Create an active category first.", true);
      return;
    }

    menuForm.reset();
    document.getElementById("menu-item-id").value = "";
    document.getElementById("menu-form-title").textContent = "Add Menu Item";
    document.getElementById("menu-available").checked = true;

    updateCategoryOptions();

    menuForm.hidden = false;
    menuForm.scrollIntoView({ behavior: "smooth" });
  });

  document.getElementById("cancel-menu-btn").addEventListener("click", () => {
    menuForm.hidden = true;
    menuForm.reset();
  });

  menuForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const id = document.getElementById("menu-item-id").value;

    const item = {
      name: document.getElementById("menu-name").value.trim(),
      description: document.getElementById("menu-description").value.trim(),
      price: Number(document.getElementById("menu-price").value),
      imageUrl: document.getElementById("menu-image").value.trim(),
      categoryId: Number(document.getElementById("menu-category").value),
      available: document.getElementById("menu-available").checked,
    };

    try {
      await request(id ? `/menu/items/${id}` : "/menu/items", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(item),
      });

      menuForm.hidden = true;
      menuForm.reset();

      showMessage("Menu item saved successfully.");
      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to save menu item.", true);
    }
  });

  menuContainer.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;

    const id = Number(button.dataset.id);
    const item = menuItems.find((menuItem) => menuItem.id === id);

    if (!item) return;

    if (button.dataset.action === "edit-menu") {
      document.getElementById("menu-item-id").value = item.id;
      document.getElementById("menu-name").value = item.name;
      document.getElementById("menu-description").value =
        item.description || "";
      document.getElementById("menu-price").value = item.price;
      document.getElementById("menu-image").value = item.imageUrl || "";
      document.getElementById("menu-available").checked = item.available;

      updateCategoryOptions();

      document.getElementById("menu-category").value =
        item.category?.id || item.categoryId || "";

      document.getElementById("menu-form-title").textContent = "Edit Menu Item";

      menuForm.hidden = false;
      menuForm.scrollIntoView({ behavior: "smooth" });
    }

    if (button.dataset.action === "delete-menu") {
      if (!confirm(`Delete menu item "${item.name}"?`)) return;

      try {
        await request(`/menu/items/${id}`, { method: "DELETE" });
        showMessage("Menu item deleted successfully.");
        await loadDashboard();
      } catch (error) {
        showMessage(error.message || "Unable to delete menu item.", true);
      }
    }
  });

  // Table management

  function renderTables() {
    if (!tables.length) {
      tableContainer.innerHTML =
        '<p class="dashboard-loading">No restaurant tables available.</p>';
      return;
    }

    tableContainer.innerHTML = `
      <div class="admin-table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Table</th>
              <th>Capacity</th>
              <th>Seating Area</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${tables
              .map(
                (table) => `
              <tr>
                <td>${escapeHTML(table.tableNumber)}</td>
                <td>${escapeHTML(table.capacity)} guests</td>
                <td>${escapeHTML(table.seatingArea)}</td>
                <td>${table.active ? "Active" : "Inactive"}</td>
                <td>
                  <div class="admin-row-actions">
                    <button class="admin-small-btn"
                      data-action="edit-table"
                      data-id="${table.id}">Edit</button>
                    <button class="admin-small-btn admin-delete-btn"
                      data-action="delete-table"
                      data-id="${table.id}">Delete</button>
                  </div>
                </td>
              </tr>
            `,
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  function resetTableForm() {
    tableForm.reset();
    document.getElementById("table-id").value = "";
    document.getElementById("table-form-title").textContent = "Add Table";
    document.getElementById("table-active").checked = true;
  }

  document.getElementById("add-table-btn").addEventListener("click", () => {
    resetTableForm();
    tableForm.hidden = false;
    tableForm.scrollIntoView({ behavior: "smooth" });
  });

  document.getElementById("cancel-table-btn").addEventListener("click", () => {
    tableForm.hidden = true;
    resetTableForm();
  });

  tableForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const id = document.getElementById("table-id").value;

    const table = {
      tableNumber: document.getElementById("table-number").value.trim(),
      capacity: Number(document.getElementById("table-capacity").value),
      seatingArea: document.getElementById("table-area").value,
      active: document.getElementById("table-active").checked,
    };

    try {
      await request(id ? `/tables/${id}` : "/tables", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify(table),
      });

      tableForm.hidden = true;
      resetTableForm();

      showMessage(
        id ? "Table updated successfully." : "Table added successfully.",
      );

      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to save table.", true);
    }
  });

  tableContainer.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;

    const id = Number(button.dataset.id);
    const table = tables.find((item) => Number(item.id) === id);

    if (!table) return;

    if (button.dataset.action === "edit-table") {
      document.getElementById("table-id").value = table.id;
      document.getElementById("table-number").value = table.tableNumber;
      document.getElementById("table-capacity").value = table.capacity;
      document.getElementById("table-area").value = table.seatingArea;
      document.getElementById("table-active").checked = table.active;
      document.getElementById("table-form-title").textContent = "Edit Table";

      tableForm.hidden = false;
      tableForm.scrollIntoView({ behavior: "smooth" });
    }

    if (button.dataset.action === "delete-table") {
      if (!confirm(`Delete table "${table.tableNumber}"?`)) return;

      try {
        await request(`/tables/${id}`, { method: "DELETE" });
        showMessage("Table deleted successfully.");
        await loadDashboard();
      } catch (error) {
        showMessage(error.message || "Unable to delete table.", true);
      }
    }
  });

  // Returns only tables that can be assigned to this reservation.
  function getTableOptions(reservation) {
    const assignedTableId = reservation.restaurantTable?.id;

    function toMinutes(time) {
      const [hours, minutes] = time.split(":").map(Number);
      return hours * 60 + minutes;
    }

    const newStart = toMinutes(reservation.reservationTime);
    const newEnd = newStart + 120;

    const availableTables = tables.filter((table) => {
      const isAssignedTable = Number(table.id) === Number(assignedTableId);

      const isAlreadyBooked = reservations.some((other) => {
        if (
          Number(other.id) === Number(reservation.id) ||
          Number(other.restaurantTable?.id) !== Number(table.id) ||
          other.reservationDate !== reservation.reservationDate ||
          other.status === "CANCELLED"
        ) {
          return false;
        }

        const existingStart = toMinutes(other.reservationTime);
        const existingEnd = existingStart + 120;

        return newStart < existingEnd && existingStart < newEnd;
      });

      return (
        isAssignedTable ||
        (table.active &&
          Number(table.capacity) >= Number(reservation.guests) &&
          !isAlreadyBooked)
      );
    });

    return `
      <option value="">${assignedTableId ? "Change table" : "Select table"}</option>
      ${availableTables
        .map(
          (table) => `
        <option value="${table.id}"
          ${Number(table.id) === Number(assignedTableId) ? "selected" : ""}>
          ${escapeHTML(table.tableNumber)} · ${escapeHTML(table.seatingArea)}
          (${escapeHTML(table.capacity)} seats)
        </option>
      `,
        )
        .join("")}
    `;
  }

  // Reservations

  function renderReservations() {
    if (!reservations.length) {
      reservationContainer.innerHTML =
        '<p class="dashboard-loading">No reservations yet.</p>';
      return;
    }

    reservationContainer.innerHTML = `
      <div class="admin-table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Booking Reference</th>
              <th>Customer</th>
              <th>Phone</th>
              <th>Date</th>
              <th>Time</th>
              <th>Guests</th>
              <th>Special Request</th>
              <th>Table</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${reservations
              .map(
                (reservation) => `
              <tr>
                <td>${escapeHTML(reservation.bookingReference || "—")}</td>
                <td>${escapeHTML(reservation.customerName)}</td>
                <td>${escapeHTML(reservation.phone || "—")}</td>
                <td>${escapeHTML(reservation.reservationDate)}</td>
                <td>${escapeHTML(reservation.reservationTime)}</td>
                <td>${escapeHTML(reservation.guests)}</td>
                <td>${escapeHTML(reservation.specialRequest || "—")}</td>
                <td>
                  <select class="admin-status-select"
                    data-action="reservation-table"
                    data-id="${reservation.id}">
                    ${getTableOptions(reservation)}
                  </select>
                </td>
                <td>
                  <select class="admin-status-select"
                    data-action="reservation-status"
                    data-id="${reservation.id}">
                    ${["PENDING", "CONFIRMED", "CANCELLED"]
                      .map(
                        (status) => `
                      <option value="${status}"
                        ${reservation.status === status ? "selected" : ""}>
                        ${status}
                      </option>
                    `,
                      )
                      .join("")}
                  </select>
                </td>
                <td>
                  <button class="admin-small-btn admin-delete-btn"
                    data-action="delete-reservation"
                    data-id="${reservation.id}">Delete</button>
                </td>
              </tr>
            `,
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  reservationContainer.addEventListener("change", async (event) => {
    const select = event.target.closest(
      'select[data-action="reservation-status"]',
    );

    if (!select) return;

    try {
      await request(`/reservations/${select.dataset.id}/status`, {
        method: "PUT",
        body: JSON.stringify(select.value),
      });

      showMessage("Reservation status updated.");
      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to update reservation.", true);
      await loadDashboard();
    }
  });

  reservationContainer.addEventListener("change", async (event) => {
    const select = event.target.closest(
      'select[data-action="reservation-table"]',
    );

    if (!select || !select.value) return;

    try {
      await request(
        `/reservations/${select.dataset.id}/table/${select.value}`,
        { method: "PUT" },
      );

      showMessage("Table assigned successfully.");
      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to assign table.", true);
      await loadDashboard();
    }
  });

  reservationContainer.addEventListener("click", async (event) => {
    const button = event.target.closest(
      'button[data-action="delete-reservation"]',
    );

    if (!button) return;

    if (!confirm("Delete this reservation permanently?")) return;

    try {
      await request(`/reservations/${button.dataset.id}`, {
        method: "DELETE",
      });

      showMessage("Reservation deleted.");
      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to delete reservation.", true);
    }
  });

  // Customer enquiries

  function renderEnquiries() {
    if (!enquiries.length) {
      enquiryContainer.innerHTML =
        '<p class="dashboard-loading">No enquiries yet.</p>';
      return;
    }

    enquiryContainer.innerHTML = `
      <div class="admin-table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Customer</th>
              <th>Subject</th>
              <th>Email</th>
              <th>Phone</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${enquiries
              .map(
                (enquiry) => `
              <tr>
                <td>${escapeHTML(enquiry.customerName)}</td>
                <td>${escapeHTML(enquiry.subject)}</td>
                <td>${escapeHTML(enquiry.email)}</td>
                <td>${escapeHTML(enquiry.phone || "—")}</td>
                <td>
                  <select class="admin-status-select"
                    data-action="enquiry-status"
                    data-id="${enquiry.id}">
                    ${["NEW", "IN_PROGRESS", "RESOLVED", "CLOSED"]
                      .map(
                        (status) => `
                      <option value="${status}"
                        ${enquiry.status === status ? "selected" : ""}>
                        ${status.replace("_", " ")}
                      </option>
                    `,
                      )
                      .join("")}
                  </select>
                </td>
                <td>
                  <div class="admin-row-actions">
                    <button class="admin-small-btn"
                      data-action="view-enquiry"
                      data-id="${enquiry.id}">View Message</button>
                    <button class="admin-small-btn admin-delete-btn"
                      data-action="delete-enquiry"
                      data-id="${enquiry.id}">Delete</button>
                  </div>
                </td>
              </tr>
            `,
              )
              .join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  enquiryContainer.addEventListener("change", async (event) => {
    const select = event.target.closest('select[data-action="enquiry-status"]');

    if (!select) return;

    try {
      await request(`/enquiries/${select.dataset.id}/status`, {
        method: "PUT",
        body: JSON.stringify(select.value),
      });

      showMessage("Enquiry status updated.");
      await loadDashboard();
    } catch (error) {
      showMessage(error.message || "Unable to update enquiry.", true);
      await loadDashboard();
    }
  });

  enquiryContainer.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");

    if (!button) return;

    const id = Number(button.dataset.id);
    const enquiry = enquiries.find((item) => Number(item.id) === id);

    if (!enquiry) return;

    if (button.dataset.action === "view-enquiry") {
      const details = [
        `Customer: ${enquiry.customerName || "—"}`,
        `Email: ${enquiry.email || "—"}`,
        `Phone: ${enquiry.phone || "—"}`,
        `Subject: ${enquiry.subject || "—"}`,
        "",
        "Message:",
        enquiry.message || "No message provided.",
      ].join("\n");

      window.alert(details);
      return;
    }

    if (button.dataset.action === "delete-enquiry") {
      if (!confirm("Delete this enquiry permanently?")) return;

      try {
        await request(`/enquiries/${id}`, {
          method: "DELETE",
        });

        showMessage("Enquiry deleted.");
        await loadDashboard();
      } catch (error) {
        showMessage(error.message || "Unable to delete enquiry.", true);
      }
    }
  });

  // Logout

  document.getElementById("logout-btn").addEventListener("click", async () => {
    try {
      await request("/admin/logout", { method: "POST" });
      window.location.href = "login.html";
    } catch (error) {
      showMessage(error.message || "Unable to log out.", true);
    }
  });

  loadDashboard();
}
