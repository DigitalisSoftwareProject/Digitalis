function rejectObject(id) {

}

function deleteObject(id) {

}

function acceptObject(id) {

}

function publishObject(id) {
    changeStatus(id, "PUBLISHED")
}

function revisionObject(id) {
    location.pathname = "/user/objekt/" + id + "/revision"
}

function changeStatus(id, status) {
    fetch("admin/objekt/status-ändern/" + id, {
        method: "PUT",
        body: status
    })
}