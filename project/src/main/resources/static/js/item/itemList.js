// 전체 물품 목록 화면의 카테고리 메뉴
document.addEventListener("DOMContentLoaded", function () {
    const sidebar = document.querySelector(".sidebar-menu");
    if (!sidebar) return;

    fetch("/categories")
        .then(response => {
            if (!response.ok) throw new Error("카테고리를 불러오지 못했습니다.");
            return response.json();
        })
        .then(categories => {
            sidebar.innerHTML = "";

            const allRow = document.createElement("div");
            const allButton = document.createElement("button");
            allButton.type = "button";
            allButton.className = "sidebar-menu-item";
            allButton.textContent = "전체 물품";
            allButton.addEventListener("click", function () {
                location.href = "/categories/category-page";
            });
            allRow.appendChild(allButton);
            sidebar.appendChild(allRow);

            categories.forEach(category => {
                const menuRow = document.createElement("div");
                const menuItem = document.createElement("button");

                menuItem.type = "button";
                menuItem.className = "sidebar-menu-item";
                menuItem.textContent = category.name;
                menuItem.addEventListener("click", function () {
                    location.href = "/categories/category-page?categoryId=" + category.id;
                });

                menuRow.appendChild(menuItem);
                sidebar.appendChild(menuRow);
            });
        })
        .catch(error => {
            sidebar.textContent = error.message;
        });
});
