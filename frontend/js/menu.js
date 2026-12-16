const categoriesContainer = document.getElementById("menu-categories");
const itemsContainer = document.getElementById("menu-items");

let allMenuItems = [];

function createTextElement(tag, className, value) {
  const element = document.createElement(tag);

  if (className) {
    element.className = className;
  }

  element.textContent = value ?? "";

  return element;
}

async function loadMenu() {
  try {
    const [categories, items] = await Promise.all([
      apiRequest("/menu/public/categories"),
      apiRequest("/menu/public/items"),
    ]);

    const activeCategories = categories.filter((category) => category.active);

    allMenuItems = items.filter(
      (item) => item.available && item.category?.active,
    );

    renderCategories(activeCategories);
    renderMenuItems(allMenuItems);
  } catch (error) {
    itemsContainer.replaceChildren(
      createTextElement(
        "p",
        "menu-message",
        "Unable to load the menu. Please try again later.",
      ),
    );

    console.error("Menu loading error:", error);
  }
}

function renderCategories(categories) {
  categoriesContainer.replaceChildren();

  const allButton = document.createElement("button");
  allButton.className = "category-btn active";
  allButton.dataset.category = "all";
  allButton.textContent = "All";

  categoriesContainer.appendChild(allButton);

  categories.forEach((category) => {
    const button = document.createElement("button");

    button.className = "category-btn";
    button.dataset.category = String(category.id);
    button.textContent = category.name;

    categoriesContainer.appendChild(button);
  });

  categoriesContainer.onclick = (event) => {
    const button = event.target.closest(".category-btn");

    if (!button || !categoriesContainer.contains(button)) return;

    categoriesContainer
      .querySelectorAll(".category-btn")
      .forEach((item) => item.classList.remove("active"));

    button.classList.add("active");

    const selectedCategory = button.dataset.category;

    const filteredItems =
      selectedCategory === "all"
        ? allMenuItems
        : allMenuItems.filter(
            (item) => String(item.category?.id) === selectedCategory,
          );

    renderMenuItems(filteredItems);
  };
}

function renderMenuItems(items) {
  itemsContainer.replaceChildren();

  if (!items.length) {
    itemsContainer.appendChild(
      createTextElement(
        "p",
        "menu-message",
        "No menu items are available yet.",
      ),
    );
    return;
  }

  items.forEach((item) => {
    const card = document.createElement("article");
    card.className = "menu-card";

    if (item.imageUrl) {
      const image = document.createElement("img");
      image.src = item.imageUrl;
      image.alt = item.name || "";
      image.loading = "lazy";

      card.appendChild(image);
    }

    const content = document.createElement("div");
    content.className = "menu-card-content";

    const name = createTextElement("h3", "", item.name);
    const description = createTextElement("p", "", item.description || "");
    const price = createTextElement(
      "span",
      "",
      `₹${Number(item.price).toFixed(2)}`,
    );

    content.append(name, description, price);
    card.appendChild(content);

    itemsContainer.appendChild(card);
  });
}

loadMenu();
