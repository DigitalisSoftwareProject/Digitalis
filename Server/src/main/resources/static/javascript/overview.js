function rejectObject(id) {

}

function deleteObject(id) {

}

function acceptObject(id) {

}

function publishObject(id) {
    changeStatus(id, "PUBLISHED")
}

function changeStatus(id, status) {
    fetch("admin/objekt/status-ändern/" + id, {
        method: "PUT",
        body: status
    })
}