function rejectObject(id) {
    changeStatus(id, "REJECTED")
}

function deleteObject(id) {
    // changeStatus(id, "")
    fetch("/admin/objekt/loeschen/" + id, {
        method: "PUT"
    })
}

function acceptObject(id) {
    changeStatus(id, "AGREED")
}

function publishObject(id) {
    changeStatus(id, "RELEASED")
}

function revisionObject(id) {
    location.pathname = "/user/objekt/" + id + "/revision"
}

function changeStatus(id, status) {
    fetch("/admin/objekt/status-ändern/" + id, {
        method: "PUT",
        body: status
    })
}