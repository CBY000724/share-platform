let currentCategoryId = "all";

document.addEventListener("DOMContentLoaded", loadCategoriesFromServer);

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
    const displayArea = document.getElementById("itemList");
    displayArea.innerHTML = "";

    const url = categoryId === "all"
        ? "/categories/all/items?page=0"
        : "/categories/" + categoryId + "/items?page=0";

    fetch(url)
        .then(response => {
            if (!response.ok) throw new Error("상품 목록을 불러오지 못했습니다.");
            return response.json();
        })
        .then(items => {
            if (items.length === 0) {
                displayArea.innerHTML = `
                    <div class="empty-state item-empty-state">
                        <p>현재 등록된 물건이 없습니다.</p>
                    </div>`;
                return;
            }

            items.forEach(item => {
                displayArea.insertAdjacentHTML("beforeend", createCardHtml(item));
            });
        })
        .catch(error => {
            displayArea.textContent = error.message;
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
