let currentCategoryId = "all";
let currentPage = 0;
let hasMoreItems = true;
let isPageLoading = false;
let listRequestId = 0;
const PAGE_SIZE = 8;
const renderedItemIds = new Set();

document.addEventListener("DOMContentLoaded", loadCategoriesFromServer);
window.addEventListener("scroll", handleItemListScroll);

function loadCategoriesFromServer() {
    const sidebar = document.querySelector(".sidebar-menu");

    fetch("/categories")
        .then(response => {
            if (!response.ok) throw new Error("카테고리를 불러오지 못했습니다.");
            return response.json();
        })
        .then(categories => {
            sidebar.innerHTML = "";

            const requestedCategoryId =
                new URLSearchParams(window.location.search).get("categoryId") || "all";

            const allRow = document.createElement("div");
            const allItem = document.createElement("button");
            allItem.type = "button";
            allItem.textContent = "전체 물품";
            allItem.className = "sidebar-menu-item";

            if (requestedCategoryId === "all") {
                allItem.classList.add("active");
                currentCategoryId = "all";
            }

            allItem.addEventListener("click", function () {
                setActiveCategory(allItem);
                loadItemList("all");
            });

            allRow.appendChild(allItem);
            sidebar.appendChild(allRow);

            categories.forEach(category => {
                const menuRow = document.createElement("div");

                const menuItem = document.createElement("button");
                menuItem.type = "button";
                menuItem.textContent = category.name;
                menuItem.className = "sidebar-menu-item";

                if (String(category.id) === requestedCategoryId) {
                    menuItem.classList.add("active");
                    currentCategoryId = category.id;
                }

                menuItem.addEventListener("click", function () {
                    setActiveCategory(menuItem);
                    loadItemList(category.id);
                });

                menuRow.appendChild(menuItem);
                sidebar.appendChild(menuRow);

            });

            loadItemList(currentCategoryId);
        })
        .catch(error => {
            sidebar.textContent = error.message;
        });
}

function setActiveCategory(selectedItem) {
    document.querySelectorAll(".sidebar-menu-item")
        .forEach(item => item.classList.remove("active"));
    selectedItem.classList.add("active");
}

function loadItemList(categoryId) {
    currentCategoryId = categoryId;
    currentPage = 0;
    hasMoreItems = true;
    isPageLoading = true;
    renderedItemIds.clear();

    const requestId = ++listRequestId;
    const displayArea = document.getElementById("itemList");
    displayArea.innerHTML = "";
    const selectedCategory = document.querySelector(".sidebar-menu-item.active");
    document.getElementById("category-list-title").textContent =
        selectedCategory ? selectedCategory.textContent : "전체 물품";
    document.getElementById("item-list-status").textContent = "물품을 불러오는 중입니다.";

    fetch(buildItemListUrl(categoryId, 0))
        .then(response => {
            if (!response.ok) throw new Error("상품 목록을 불러오지 못했습니다.");
            return response.json();
        })
        .then(items => {
            if (requestId !== listRequestId) return;

            if (items.length === 0) {
                hasMoreItems = false;
                document.getElementById("item-list-status").textContent = "표시할 물품이 없습니다.";
                displayArea.innerHTML = `
                    <div class="empty-state item-empty-state">
                        <p>현재 등록된 물건이 없습니다.</p>
                    </div>`;
                return;
            }

            appendItems(items);
            currentPage = 0;
            hasMoreItems = items.length === PAGE_SIZE;
        })
        .catch(error => {
            if (requestId === listRequestId) {
                displayArea.textContent = error.message;
            }
        })
        .finally(() => {
            if (requestId === listRequestId) {
                isPageLoading = false;
                updateItemListStatus();
                // 화면이 길지 않아 스크롤할 수 없는 경우에도 다음 목록을 채웁니다.
                if (renderedItemIds.size > 0) handleItemListScroll();
            }
        });
}

function buildItemListUrl(categoryId, page) {
    return categoryId === "all"
        ? "/categories/all/items?page=" + page
        : "/categories/" + categoryId + "/items?page=" + page;
}

// 스크롤이 목록 하단 200px 근처에 도달하면 다음 페이지를 요청합니다.
function handleItemListScroll() {
    const displayArea = document.getElementById("itemList");
    if (!displayArea || isPageLoading || !hasMoreItems) return;

    const scrollBottom = window.innerHeight + window.scrollY;
    const pageHeight = document.documentElement.scrollHeight;

    if (scrollBottom >= pageHeight - 200) {
        loadNextItemPage();
    }
}

// 다음 페이지는 기존 상품 아래에 추가합니다. 첫 페이지로 되돌아가지 않습니다.
function loadNextItemPage() {
    if (isPageLoading || !hasMoreItems) return;

    isPageLoading = true;
    const requestedCategoryId = currentCategoryId;
    const requestedPage = currentPage + 1;
    const requestId = listRequestId;

    fetch(buildItemListUrl(requestedCategoryId, requestedPage))
        .then(response => {
            if (!response.ok) throw new Error("다음 상품을 불러오지 못했습니다.");
            return response.json();
        })
        .then(items => {
            // 요청 중 카테고리를 바꿨다면 이전 카테고리 결과는 화면에 넣지 않습니다.
            if (requestId !== listRequestId) return;

            if (items.length === 0) {
                hasMoreItems = false;
                updateItemListStatus();
                return;
            }

            appendItems(items);
            currentPage = requestedPage;
            hasMoreItems = items.length === PAGE_SIZE;
            updateItemListStatus();
        })
        .catch(error => {
            console.error(error);
        })
        .finally(() => {
            if (requestId === listRequestId) {
                isPageLoading = false;
            }
        });
}

function appendItems(items) {
    const displayArea = document.getElementById("itemList");

    items.forEach(item => {
        // 같은 상품 ID가 이미 화면에 있으면 중복으로 추가하지 않습니다.
        if (renderedItemIds.has(item.id)) return;
        renderedItemIds.add(item.id);
        displayArea.appendChild(createItemCard(item));
    });
    window.FavoriteButtons.refresh();
}

// 사용자 입력은 HTML 문자열로 합치지 않고 textContent로 표시합니다.
function createItemCard(item) {
    const price = item.price == null
        ? "가격 문의"
        : Number(item.price).toLocaleString() + "원";
    const card = document.createElement("article");
    card.className = "item-card-box favorite-card";
    const link = document.createElement("a");
    link.href = "/items/item/" + item.id;
    const image = document.createElement(item.imageUrl ? "img" : "span");
    image.className = "item-card-image";
    if (item.imageUrl) {
        image.src = item.imageUrl;
        image.alt = item.title;
    } else {
        image.classList.add("item-card-placeholder");
        image.textContent = "📦";
        image.setAttribute("aria-label", "등록된 사진 없음");
    }
    const content = document.createElement("div");
    content.className = "item-card-content";
    const category = document.createElement("p");
    category.className = "item-card-category";
    category.textContent = item.categoryName || "미분류";
    const title = document.createElement("p");
    title.className = "item-card-title";
    title.textContent = item.title;
    const priceLabel = document.createElement("p");
    priceLabel.className = "item-card-price";
    // [변경] 물품 가격이 1일 대여료 기준임을 카드 목록에도 통일해 표시합니다.
    priceLabel.textContent = price + (item.price == null ? "" : " / 1일");
    content.append(category, title, priceLabel);
    link.append(image, content);
    const heart = document.createElement("button");
    heart.type = "button";
    heart.className = "favorite-heart";
    heart.dataset.favoriteId = item.id;
    if (item.ownerId != null) heart.dataset.ownerId = item.ownerId;
    heart.setAttribute("aria-label", "찜하기");
    heart.setAttribute("aria-pressed", "false");
    heart.textContent = "♡";
    card.append(link, heart);
    return card;
}

// 전체 건수로 오해하지 않도록 지금까지 불러온 개수라고 표시합니다.
function updateItemListStatus() {
    if (renderedItemIds.size === 0) return;
    document.getElementById("item-list-status").textContent =
        "불러온 물품 " + renderedItemIds.size + "개" + (hasMoreItems ? " · 아래로 내려 더 보기" : " · 마지막 물품입니다.");
}
