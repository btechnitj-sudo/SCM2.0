console.log("admin");

const input = document.querySelector("#image_file_input");

input.addEventListener("click", function () {
  this.value = ""; // allow selecting the same file again
});

input.addEventListener("change", function (event) {
  const file = event.target.files[0];
  if (!file) return;

  const reader = new FileReader();

  reader.onload = function (e) {
    const previewImage = document.querySelector("#upload_image_preview");
    previewImage.src = e.target.result;
    previewImage.classList.remove("hidden");
  };

  reader.readAsDataURL(file);
});