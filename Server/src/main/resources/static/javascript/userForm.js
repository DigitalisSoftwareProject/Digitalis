document.getElementById("form").addEventListener("submit", (e) => {
    e.preventDefault();

    if (!e.target.checkValidity()) return;

    const formData = Object.fromEntries(new FormData(e.target).entries());

    // check triggers

});


// function loadReferenceObjects(id) {
//     alert(id)
// }

window.addEventListener("load", async (e) => {
    const selectTags = document.getElementsByTagNameNS("http://www.w3.org/1999/xhtml", "select");

    // load the objects to select
    const dataObjectsRequest = await fetch("/api/user/objekte/eigene");
    const dataObjects = await dataObjectsRequest.json();

    for (let selectTag of selectTags) {
        for (let dataObject of dataObjects)
            selectTag.innerHTML += `<option value="${dataObject.objectID}">${dataObject.objectID}</option>`
    }
});