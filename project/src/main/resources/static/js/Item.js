// 화면 출력에 사용할 문자열을 HTML로 해석하지 않도록 바꿉니다.
function escapeHtml(value) {
    return String(value == null ? "" : value).replace(/[&<>"']/g, function (character) {
        return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[character];
    });
}

function showItemError(error) {
    const target = document.getElementById("itemError");
    if (target) target.textContent = error.message || "요청을 처리하지 못했습니다.";
}

// 읽기 요청은 그대로 보내고, 등록·삭제 요청에는 CSRF 헤더를 함께 보냅니다.
async function itemRequest(url, options = {}) {
    const headers = new Headers(options.headers || {});
    if (options.method && options.method !== "GET") {
        headers.set(document.querySelector('meta[name="_csrf_header"]').content,
                    document.querySelector('meta[name="_csrf"]').content);
    }
    options.headers = headers;
    const response = await fetch(url, options);
    if (response.redirected && new URL(response.url).pathname === "/member/login") {
        window.location.href = response.url;
        throw new Error("로그인이 필요합니다.");
    }
    if (!response.ok) {
        if (response.status === 401 || response.status === 403) {
            throw new Error("로그인과 접근 권한을 확인해 주세요. 화면을 새로고침한 뒤 다시 시도하세요.");
        }
        if (response.status === 400 || response.status === 409) {
            throw new Error(await response.text());
        }
        if (response.status === 413) throw new Error("이미지는 최대 2MB까지 업로드할 수 있습니다.");
        throw new Error("요청에 실패했습니다. 오류 코드: " + response.status);
    }
    return response;
}

const currentMemberId = document.querySelector('meta[name="current-member-id"]').content;
const isAdmin = document.querySelector('meta[name="is-admin"]').content === "true";

function hh() {
    const keyword = document.getElementById("itemSearch").value.trim();
    window.location.href = "/items?keyword=" + encodeURIComponent(keyword);
}

let currentCategoryId = 1;
let isManagementMode = false;

let currentPage = 0;
let isPageLoading = false;
let hasMoreItems = true;

document.addEventListener("DOMContentLoaded", function () {
    loadCategoriesFromServer();
});

function openModal() {
    if (!currentMemberId) {
        window.location.href = "/member/login";
        return;
    }
    document.getElementById("productModal").style.display = "flex";
}
function closeModal() { document.getElementById("productModal").style.display = "none"; }

function loadCategoriesFromServer() {
    itemRequest("/categories")
        .then(response => response.json())
        .then(categories => {
            const sidebar = document.querySelector(".sidebar-menu");
            const selectBox = document.getElementById("inputCategory");

            sidebar.innerHTML = "";
            selectBox.innerHTML = "";
            if (categories.length === 0) {
                document.getElementById("itemList").textContent = "카테고리를 먼저 등록해 주세요.";
                document.getElementById("loadMore").hidden = true;
                return;
            }

            categories.forEach((category, index) => {
                const menuRow = document.createElement("div");

                if (isManagementMode) {
                    menuRow.innerHTML = `<input type="checkbox" class="category-check" value="${category.id}" data-name="${escapeHtml(category.name)}" style="cursor:pointer; width:16px; height:16px;">`;
                }

                const pTag = document.createElement("p");
                pTag.textContent = category.name;

                if (index === 0 && !isManagementMode) {
                    pTag.classList.add("active");
                    currentCategoryId = category.id;
                    loadItemList(category.id);
                }

                pTag.addEventListener("click", function () {
                    if (isManagementMode) return;
                    document.querySelectorAll(".sidebar-menu p").forEach(p => p.classList.remove("active"));
                    pTag.classList.add("active");
                    loadItemList(category.id);
                });

                menuRow.appendChild(pTag);
                sidebar.appendChild(menuRow);
                selectBox.innerHTML += `<option value="${category.id}">${escapeHtml(category.name)}</option>`;
            });

            const modeButton = document.createElement("button");
            modeButton.className = "heaber-button";
            modeButton.style.width = "100%";
            modeButton.style.marginTop = "20px";
            modeButton.textContent = isManagementMode ? " 선택 삭제 " : "🗑️";

            modeButton.addEventListener("click", function () {
                if (!isManagementMode) {
                    isManagementMode = true;
                    loadCategoriesFromServer();
                    return;
                }

                const checkedBoxes = document.querySelectorAll(".category-check:checked");
                if (checkedBoxes.length === 0) {
                    isManagementMode = false;
                    loadCategoriesFromServer();
                    return;
                }

                if (!confirm(`선택한 ${checkedBoxes.length}개의 카테고리를 일괄 삭제하시겠습니까?`)) return;

                let count = 0;
                checkedBoxes.forEach(box => {
                    itemRequest("/categories/" + box.value, { method: "DELETE" })
                        .then(response => {
                            count++;

                            if (count === checkedBoxes.length) {
                                isManagementMode = false;
                                loadCategoriesFromServer();
                            }
                        }).catch(error => {
                            count++;
                            showItemError(error);
                            if (count === checkedBoxes.length) {
                                isManagementMode = false;
                                loadCategoriesFromServer();
                            }
                        });
                });
            });
            if (currentMemberId) sidebar.appendChild(modeButton);
        }).catch(showItemError);
}

function loadItemList(categoryId) {
    currentCategoryId = categoryId;
    const displayArea = document.getElementById("itemList");

    currentPage = 0;
    hasMoreItems = true;
    isPageLoading = false;

    itemRequest("/categories/" + categoryId + "/items?page=0")
        .then(response => response.json())
        .then(items => {
            displayArea.innerHTML = "";
            hasMoreItems = items.length === 6;
            document.getElementById("loadMore").hidden = !hasMoreItems;
            if (items.length === 0) {
                displayArea.innerHTML = `<div style="width:100%; text-align:center; padding:60px 0; color:#888;">현재 등록된 물건이 없습니다.</div>`;
                return;
            }

            items.forEach(item => {
                displayArea.innerHTML += createCardHtml(item);
            });
        }).catch(showItemError);
}

function appendNextItemList(categoryId, page) {
    if (isPageLoading || !hasMoreItems) return;
    isPageLoading = true;

    itemRequest("/categories/" + categoryId + "/items?page=" + page)
        .then(response => response.json())
        .then(items => {
            const displayArea = document.getElementById("itemList");

            if (items.length === 0) {
                hasMoreItems = false;
                document.getElementById("loadMore").hidden = true;
                isPageLoading = false;
                return;
            }

            items.forEach(item => {
                displayArea.innerHTML += createCardHtml(item);
            });

            currentPage = page;
            hasMoreItems = items.length === 6;
            document.getElementById("loadMore").hidden = !hasMoreItems;
            isPageLoading = false;
        })
        .catch(error => { isPageLoading = false; showItemError(error); });
}
function createCardHtml(item) {
    const canManage = currentMemberId && (isAdmin || String(item.ownerId) === currentMemberId);
    const imageUrl = item.imageUrl || "/images/item-placeholder.svg";
    return `
        <div class="item-card-box">
            <img src="${escapeHtml(imageUrl)}" alt="${escapeHtml(item.title)}" class="item-card-image">
            <div class="item-card-content">
                <a href="/items/item/${item.id}" class="item-card-title">${escapeHtml(item.title)}</a>
                <p class="item-card-price">${Number(item.price).toLocaleString()}원</p>
            </div>
            ${canManage ? `<div class="item-card-btn-area"><button class="item-delete-btn" onclick="deleteItem(${item.id})">삭제하기</button></div>` : ""}
        </div>`;
}

function createNewItem() {
    const categorySelect = document.getElementById("inputCategory");
    const titleInput = document.getElementById("inputTitle");
    const priceInput = document.getElementById("inputPrice");
    const fileInput = document.getElementById("inputFile");

    if (titleInput.value.trim() === "" || priceInput.value.trim() === "") {
        alert("상품 이름과 가격을 입력해 주세요!");
        return;
    }

    const dataBucket = new FormData();
    dataBucket.append("title", titleInput.value);
    dataBucket.append("price", priceInput.value);
    dataBucket.append("categoryId", categorySelect.value);
    dataBucket.append("description", document.getElementById("inputDescription").value);
    if (fileInput.files.length > 0) dataBucket.append("file", fileInput.files[0]);

    itemRequest("/categories/items", { method: "POST", body: dataBucket })
        .then(response => {
            if (response.ok) {
                alert("DB에 상품 등록 성공!");
                titleInput.value = ""; priceInput.value = ""; fileInput.value = "";
                document.getElementById("inputDescription").value = "";
                closeModal();
                loadItemList(Number(categorySelect.value));
            }
        }).catch(showItemError);
}

function deleteItem(itemId) {
    if (confirm("정말 삭제하시겠습니까?") === false) return;
    itemRequest("/categories/items/" + itemId, { method: "DELETE" }).then(response => {
        if (response.ok) { alert("삭제 완료!"); loadItemList(currentCategoryId); }
    }).catch(showItemError);
}

function addNewCategoryInModal() {
    const newName = prompt("새로 추가할 카테고리 이름을 입력해 주세요:");
    if (!newName || newName.trim() === "") return;

    itemRequest("/categories", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: newName.trim() })
    }).then(response => {
        if (response.ok) {
            alert(`DB에 [${newName}] 등록 성공!`);
            loadCategoriesFromServer();
        }
    }).catch(showItemError);
}
