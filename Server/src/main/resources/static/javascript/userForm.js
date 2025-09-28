document.getElementById("form").addEventListener("submit", (e) => {
    e.preventDefault();

    if (!e.target.checkValidity()) return;

    const formData = Object.fromEntries(new FormData(e.target).entries());

    // check triggers

});