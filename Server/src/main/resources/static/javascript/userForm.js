document.getElementById("form").addEventListener("submit", async (e) => {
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
    const response = await fetch(`/api/user/meldeformulare/${formName}/${username}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(finalObject)
    }

    )
});