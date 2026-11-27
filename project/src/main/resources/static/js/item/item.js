let currentCategoryId = "all";
let currentPage = 0;
let hasMoreItems = true;
let isPageLoading = false;
let listRequestId = 0;
const PAGE_SIZE = 6;
const renderedItemIds = new Set();

document.addEventListener("DOMContentLoaded", loadCategoriesFromServer);
window.addEventListener("scroll", handleItemListScroll);

function openModal() {
    document.getElementById("productModal").style.display = "flex";
}

function closeModal() {
    document.getElementById("productModal").style.display = "none";
}

function loadCategoriesFromServer() {
    const sidebar = document.querySelector(".sidebar-menu");
    const selectBox = document.getElementById("inputCategory");

    fetch("/categories")
        .then(response => {
            if (!response.ok) throw new Error("카테고리를 불러오지 못했습니다.");
            return response.json();
        })
        .then(categories => {
            sidebar.innerHTML = "";
            selectBox.innerHTML = "";

            const requestedCategoryId =
                new URLSearchParams(window.location.search).get("categoryId") || "all";

            const allRow = document.createElement("div");
            const allItem = document.createElement("p");
            allItem.textContent = "전체보기";
            allItem.className = "sidebar-menu-item";

            if (requestedCategoryId === "all") {
                allItem.classList.add("active");
                currentCategoryId = "all";
                loadItemList("all");
            }

            allItem.addEventListener("click", function () {
                setActiveCategory(allItem);
                loadItemList("all");
            });

            allRow.appendChild(allItem);
            sidebar.appendChild(allRow);

            categories.forEach(category => {
                const menuRow = document.createElement("div");

                const menuItem = document.createElement("p");
                menuItem.textContent = category.name;
                menuItem.className = "sidebar-menu-item";

                if (String(category.id) === requestedCategoryId) {
                    menuItem.classList.add("active");
                    currentCategoryId = category.id;
                    loadItemList(category.id);
                }

                menuItem.addEventListener("click", function () {
                    setActiveCategory(menuItem);
                    loadItemList(category.id);
                });

                menuRow.appendChild(menuItem);
                sidebar.appendChild(menuRow);

                const option = document.createElement("option");
                option.value = category.id;
                option.textContent = category.name;
                selectBox.appendChild(option);
            });

            if (categories.length > 0) {
                selectBox.value = currentCategoryId === "all"
                    ? String(categories[0].id)
                    : String(currentCategoryId);
            }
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

    fetch(buildItemListUrl(categoryId, 0))
        .then(response => {
            if (!response.ok) throw new Error("상품 목록을 불러오지 못했습니다.");
            return response.json();
        })
        .then(items => {
            if (requestId !== listRequestId) return;

            if (items.length === 0) {
                hasMoreItems = false;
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
                return;
            }

            appendItems(items);
            currentPage = requestedPage;
            hasMoreItems = items.length === PAGE_SIZE;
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
        displayArea.insertAdjacentHTML("beforeend", createCardHtml(item));
    });
}

function createCardHtml(item) {
    const imageUrl = item.imageUrl || "https://placehold.co/300x200";
    const price = item.price == null
        ? "가격 문의"
        : Number(item.price).toLocaleString() + "원";

    return `
        <a class="item-card-box" href="/items/item/${item.id}">
            <img src="${imageUrl}" alt="${item.title}" class="item-card-image">
            <div class="item-card-content">
                <p class="item-card-title">${item.title}</p>
                <p class="item-card-price">${price}</p>
            </div>
        </a>`;
}

function createNewItem() {
    const categorySelect = document.getElementById("inputCategory");
    const titleInput = document.getElementById("inputTitle");
    const priceInput = document.getElementById("inputPrice");
    const descriptionInput = document.getElementById("inputDescription");
    const fileInput = document.getElementById("inputFile");

    if (titleInput.value.trim() === "" || priceInput.value.trim() === "") {
        alert("상품 이름과 가격을 입력해 주세요!");
        return;
    }

    const dataBucket = new FormData();

    dataBucket.append("title", titleInput.value);
    dataBucket.append("description", descriptionInput.value);
    dataBucket.append("price", priceInput.value);
    dataBucket.append("categoryId", categorySelect.value);

    if (fileInput.files.length > 0) {
        if (fileInput.files[0].size > 2 * 1024 * 1024) {
            alert("사진은 2MB 이하로 선택해 주세요.");
            return;
        }
        dataBucket.append("image", fileInput.files[0]);
    }

    const csrfToken = document.querySelector('meta[name="_csrf"]').content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

    fetch("/items/add", {
        method: "POST",
        credentials: "same-origin",
        headers: {
            [csrfHeader]: csrfToken
        },
        body: dataBucket
    })
        .then(response => {
            if (!response.ok) {
                if (response.status === 400) {
                    return response.text().then(message => {
                        throw new Error(message);
                    });
                }
                throw new Error("상품 등록 실패! 로그인 상태와 입력값을 확인해 주세요.");
            }
            return response.json();
        })
        .then(itemId => {
            alert("상품 등록 성공!");

            titleInput.value = "";
            priceInput.value = "";
            descriptionInput.value = "";
            if(fileInput) {
                fileInput.value = "";
            }
            closeModal();
            loadItemList(Number(categorySelect.value));
        })
        .catch(error => {
            alert(error.message);
            console.error(error);
        });
}
