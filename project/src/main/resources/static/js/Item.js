let currentCategoryId = 1;
let isManagementMode = false;

let currentPage = 0;
let isPageLoading = false;
let hasMoreItems = true;

document.addEventListener("DOMContentLoaded", function () {
    loadCategoriesFromServer();
});

function openModal() { document.getElementById("productModal").style.display = "flex"; }
function closeModal() { document.getElementById("productModal").style.display = "none"; }

function loadCategoriesFromServer() {
    fetch("/categories")
        .then(response => response.json())
        .then(categories => {
            const sidebar = document.querySelector(".sidebar-menu");
            const selectBox = document.getElementById("inputCategory");

            sidebar.innerHTML = "";
            selectBox.innerHTML = "";
            if (categories.length === 0) return;

            categories.forEach((category, index) => {
                const menuRow = document.createElement("div");

                if (isManagementMode) {
                    menuRow.innerHTML = `<input type="checkbox" class="category-check" value="${category.id}" data-name="${category.name}" style="cursor:pointer; width:16px; height:16px;">`;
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
                selectBox.innerHTML += `<option value="${category.id}">${category.name}</option>`;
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
                    fetch("/categories/" + box.value, { method: "DELETE" })
                        .then(response => {
                            count++;
                            if (!response.ok) alert(`⚠️ [${box.dataset.name}] 삭제 실패: 내부에 물건이 들어있습니다.`);
                            if (count === checkedBoxes.length) {
                                isManagementMode = false;
                                loadCategoriesFromServer();
                            }
                        });
                });
            });
            sidebar.appendChild(modeButton);
        });
}

function loadItemList(categoryId) {
    currentCategoryId = categoryId;
    const displayArea = document.getElementById("itemList");

    currentPage = 0;
    hasMoreItems = true;
    isPageLoading = false;

    fetch("/categories/" + categoryId + "/items?page=0")
        .then(response => response.json())
        .then(items => {
            displayArea.innerHTML = "";
            if (items.length === 0) {
                displayArea.innerHTML = `<div style="width:100%; text-align:center; padding:60px 0; color:#888;">현재 등록된 물건이 없습니다.</div>`;
                return;
            }

            items.forEach(item => {
                displayArea.innerHTML += createCardHtml(item);
            });
        });
}

function appendNextItemList(categoryId, page) {
    isPageLoading = true;

    fetch("/categories/" + categoryId + "/items?page=" + page)
        .then(response => response.json())
        .then(items => {
            const displayArea = document.getElementById("itemList");

            if (items.length === 0) {
                hasMoreItems = false;
                isPageLoading = false;
                return;
            }

            items.forEach(item => {
                displayArea.innerHTML += createCardHtml(item);
            });

            isPageLoading = false;
        })
        .catch(() => { isPageLoading = false; });
}
function createCardHtml(item) {
    return `
        <div class="item-card-box">
            <img src="${item.description ? item.description : 'https://placehold.co'}" class="item-card-image">
            <div class="item-card-content">
                <p class="item-card-title">${item.title}</p>
                <p class="item-card-price">${Number(item.price).toLocaleString()}원</p>
            </div>
            <div class="item-card-btn-area">
                <button class="item-delete-btn" onclick="deleteItem(${item.id})">삭제하기</button>
            </div>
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
    dataBucket.append("file", fileInput.files[0]);

    fetch("/categories/items", { method: "POST", body: dataBucket })
        .then(response => {
            if (response.ok) {
                alert("DB에 상품 등록 성공!");
                titleInput.value = ""; priceInput.value = ""; fileInput.value = "";
                closeModal();
                loadItemList(Number(categorySelect.value));
            }
        });
}

function deleteItem(itemId) {
    if (confirm("정말 삭제하시겠습니까?") === false) return;
    fetch("/categories/items/" + itemId, { method: "DELETE" }).then(response => {
        if (response.ok) { alert("삭제 완료!"); loadItemList(currentCategoryId); }
    });
}

function addNewCategoryInModal() {
    const newName = prompt("새로 추가할 카테고리 이름을 입력해 주세요:");
    if (!newName || newName.trim() === "") return;

    fetch("/categories", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: newName.trim() })
    }).then(response => {
        if (response.ok) {
            alert(`DB에 [${newName}] 등록 성공!`);
            loadCategoriesFromServer();
        }
    });
}
