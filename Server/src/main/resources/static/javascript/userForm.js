// for filling out the form
document.getElementById("form")?.addEventListener("submit", async (e) => {
    const { finalObject, username, formName } = await getDataObject(e);
    const response = await fetch(`/api/user/meldeformulare/${formName}/${username}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(finalObject)
    }

    )

    location.pathname = "/user/home"
});

// for the revision of an existing object
document.getElementById("revisionForm")?.addEventListener("submit", async (e) => {
    const { finalObject, username, formName } = await getDataObject(e);
    print(location.pathname.split("/")[3])

    const response = await fetch(`/api/user/objekt/revision/${location.pathname.split("/")[3]}`,
        {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(finalObject)
        })

    location.pathname = "/user/home"

});


async function getDataObject(e) {
    e.preventDefault();

    if (!e.target.checkValidity()) return;

    const formData = Object.fromEntries(new FormData(e.target).entries());
    const finalObject = {
        "creationDate": Date.now().toString(),
        "objectAttributes": [],
        "status": "OPEN"
    }

    for (let formKey in formData) {
        const attributeInfo = formKey.split(",;,")
        const attributeDataType = attributeInfo[0]
        const attributeName = attributeInfo[1]
        finalObject.objectAttributes.push({
            "attributeType": attributeDataType,
            "attributevalue": formData[formKey],
            "name": attributeName
        })
    }

    // check triggers
    console.log(formData);
    console.log(finalObject);


    const usernameResponse = await fetch("/api/user/name");
    const username = await (await usernameResponse.text()).replaceAll('"', '')
    console.log(username);



    const formName = location.pathname.split("/")[3]
    return { finalObject, username, formName }
}

window.addEventListener("load", async (e) => {

    const selectTags = document.getElementsByClassName("reference-datatype")

    // load the objects to select
    const dataObjectsRequest = await fetch("/api/user/objekte/eigene");
    const dataObjects = await dataObjectsRequest.json();

    for (let selectTag of selectTags) {
        for (let dataObject of dataObjects)
            selectTag.innerHTML += `<option value="${dataObject.objectID}">ID${dataObject.objectID}</option>`
    }
});
