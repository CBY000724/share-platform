let currentCategoryId = 1;
let isManagementMode = false;

let currentPage = 0;
let hasMoreItems = true;
let isPageLoading = false;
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

            const parameters = new URLSearchParams(window.location.search);
            const requestedCategoryId = parameters.get("categoryId");
            let initialCategoryId =  requestedCategoryId ||"all";

            const allMenuRow = document.createElement("div");
            const allPTag = document.createElement("p");

            allPTag.textContent = "전체보기";

            if (initialCategoryId === "all" && !isManagementMode) {
                allPTag.classList.add("active");
                currentCategoryId = "all";
                loadItemList("all");
            }

            allPTag.addEventListener("click", function () {
                if (isManagementMode) return;

                document.querySelectorAll(".sidebar-menu p")
                    .forEach(p => p.classList.remove("active"));

                allPTag.classList.add("active");
                loadItemList("all");
            });

            allMenuRow.appendChild(allPTag);
            sidebar.appendChild(allMenuRow);

            categories.forEach((category, index) => {
                const menuRow = document.createElement("div");

                if (isManagementMode) {
                    menuRow.innerHTML = `<input type="checkbox" class="category-check" value="${category.id}" data-name="${category.name}" style="cursor:pointer; width:16px; height:16px;">`;
                }

                const pTag = document.createElement("p");
                pTag.textContent = category.name;

                if (String(category.id) === initialCategoryId && !isManagementMode) {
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

            // 등록 창의 카테고리도 현재 선택과 맞춥니다.
            selectBox.value = currentCategoryId === "all"
                ? String(categories[0].id)
                : String(currentCategoryId);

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
    isPageLoading =  true;

    displayArea.innerHTML = "";

    const url = categoryId === "all"
        ? "/categories/all/items?page=0"
        : "/categories/" + categoryId + "/items?page=0";

    fetch(url)
        .then(function (response) {
            if (!response.ok) {
                throw new Error("상품 목록을 불러오지 못했습니다.");
            }
            return response.json();
        })
        .then(function (items) {
            if (items.length === 0) {
                hasMoreItems = false;
                displayArea.innerHTML = `
                    <div style="width:100%; text-align:center; padding:60px 0; color:#888;">
                        현재 등록된 물건이 없습니다.
                    </div>`;
                return;
            }
            console.log("다음 페이지 상품 추가 완료:", items.length);
            items.forEach(item => {
                displayArea.innerHTML += createCardHtml(item);
            });
        })
        .catch(function (error) {
            displayArea.textContent = error.message;
        })
        .finally(function () {
            isPageLoading = false;
            loadNextPageIfNeeded();
        });
}
function loadNextPageIfNeeded() {
    const displayArea = document.getElementById("itemList");

    if (!displayArea) return;

    const itemListBottom = displayArea.getBoundingClientRect().bottom;

    if (
        hasMoreItems &&
        !isPageLoading &&
        itemListBottom <= window.innerHeight + 200
    ) {
        appendNextItemList(currentCategoryId, currentPage + 1);
    }
}
function appendNextItemList(categoryId, page) {
    if (isPageLoading) return;

    isPageLoading = true;

    function fetchItems(targetPage) {
        const url = categoryId === "all"
            ? "/categories/all/items?page=" + targetPage
            : "/categories/" + categoryId + "/items?page=" + targetPage;

        return fetch(url)
            .then(function (response) {
                if (!response.ok) {
                    throw new Error("상품 목록을 불러오지 못했습니다.");
                }
                return response.json();
            })
            .then(function (items) {

                // 마지막 페이지라면 첫 페이지로 돌아가기
                if (items.length === 0 && targetPage !== 0) {
                    return fetchItems(0);
                }

                // 상품 자체가 하나도 없다면 종료
                if (items.length === 0) {
                    hasMoreItems = false;
                    return;
                }

                const displayArea = document.getElementById("itemList");

                items.forEach(item => {
                    displayArea.insertAdjacentHTML(
                        "beforeend",
                        createCardHtml(item)
                    );
                });

                currentPage = targetPage;
                hasMoreItems = true;
            });
    }

    fetchItems(page)
        .catch(function (error) {
            console.error(error);
        })
        .finally(function () {
            isPageLoading = false;
            loadNextPageIfNeeded();
        });
}
function createCardHtml(item) {
    return `
        <div class="item-card-box"
             onclick="location.href='/items/item/${item.id}'"
             style="cursor: pointer;">

            <img src="${item.imageUrl ? item.imageUrl : 'https://placehold.co/300x200'}"
                 class="item-card-image">

            <div class="item-card-content">
                <p class="item-card-title">${item.title}</p>
                <p class="item-card-price">${Number(item.price).toLocaleString()}원</p>
            </div>
        </div>`;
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
window.addEventListener("scroll", function () {
    const scrollBottom =
        window.innerHeight + window.scrollY;

    const pageHeight =
        document.documentElement.scrollHeight;

    if (
        scrollBottom >= pageHeight - 200 &&
        hasMoreItems &&
        !isPageLoading
    ) {
        appendNextItemList(currentCategoryId, currentPage + 1);
    }
});