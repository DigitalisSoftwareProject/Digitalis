const table = document.getElementById("table")
const rowIndexes = []
const triggers = {}
let currentIndexForPopup = null

addRow()

// insert new row into table after button has been clicked
document.getElementById("add-field").addEventListener("click", addRow);

function addRow(e) {
    // the list "rowIndexes" is always sorted, because the biggest number is always the last one
    // the new number is always the last one + 1
    index = rowIndexes.length == 0 ? 0 : rowIndexes[rowIndexes.length - 1] + 1

    rowIndexes.push(index)
    triggers[index] = []

    table.insertAdjacentHTML("beforeend", `
        <tr id="row${index}">
            <td>
                <input type="text" id="name${index}" placeholder="Name des Attributs">
            </td>

            <td>
                <select name="datatype" id="datatype${index}" onchange="handleDatatypeChange(this.value, ${index})">
                    <option value="" selected disabled style="font-style: italic;">Datentyp auswählen</option>
                    <option value="STRING">Text</option>
                    <option value="INTEGER">Ganzzahl</option>
                    <option value="DOUBLE">Kommazahl</option>
                    <option value="DATE">Datum</option>
                    <option value="REFERENCE">Referenz</option>
            </td>

            <td>
                <input type="checkbox" id="required${index}">
            </td>

            <td class="trigger-column active" id="trigger${index}">
                <div id="trigger-list${index}"></div>
                <button onclick="openPopup(${index})">Trigger hinzufügen</button>
            </td>

            <td>
                <button onclick="removeRow(${index})">entfernen</button>
            </td>
        </tr>
        `)
}

function removeRow(index) {
    const row = document.getElementById(`row${index}`);
    row.remove()

    // remove element from rowIndexes
    const elementIndex = rowIndexes.indexOf(index)
    if (elementIndex !== -1) {
        rowIndexes.splice(elementIndex, 1)
    } else {
        alert("Aufgrund eines Fehlers konnte die Zeile nicht gelöscht werden")
    }

}

// ----------
// POPUP
// ----------

function openPopup(index) {
    // later needed for the saving process
    currentIndexForPopup = index

    // check if the datatype for that row has been specified
    const rowDataType = document.getElementById(`datatype${index}`)
    if (rowDataType.value == "") return alert("Bitte wählen Sie für diese Zeile erst einen Datentyp aus")

    // open the popup
    const popup = document.getElementById("popup")
    popup.classList.add("active")
    const back = document.getElementById("back")
    back.classList.add("active")

    // set comparison type options
    const comparisonType = document.getElementById("comparison-type")
    comparisonType.innerHTML = `<option value="" selected disabled>Vergleichsart auswählen</option>` // remove the previous options and set the default option
    switch (rowDataType.value) {
        case "STRING":
            comparisonType.innerHTML += `
                <option value="CONTAINS">Enthält</option>
                <option value="CONTAINSNOT">Enthält nicht</option>`
            break;
        case "INTEGER":
        case "DOUBLE":
            comparisonType.innerHTML += `
                <option value="GREATER">Größer</option>
                <option value="SMALLER">Kleiner</option>
                <option value="EQUAL">Gleich</option>
                <option value="NOTEQUAL">Ungleich</option>`
            break;
        case "DATE":
            comparisonType.innerHTML += `
                <option value="GREATER">Nach</option>
                <option value="SMALLER">Vor</option>
                <option value="EQUAL">Gleich</option>`
            break;
    }

    // set the comparison value input field
    const comparisonValueInput = document.getElementById("comparison-value-input")
    switch (rowDataType.value) {
        case "DATE":
            comparisonValueInput.innerHTML = `<input type="date" id="comparison-value">`
            break;
        case "INTEGER":
        case "DOUBLE":
            comparisonValueInput.innerHTML = `<input type="text" pattern="\\d*" inputmode="numeric" id="comparison-value">`
            break;
        case "STRING":
            comparisonValueInput.innerHTML = `<input type="text" id="comparison-value">`
    }
}

// close popup
function closePopup() {
    const popup = document.getElementById("popup")
    popup.classList.remove("active")
    const back = document.getElementById("back")
    back.classList.remove("active")
}
document.getElementById("close-popup").addEventListener("click", closePopup)


// save trigger from popup
document.getElementById("save-trigger").addEventListener("click", (e) => {
    // get all the values
    const conditiontype = document.getElementById("comparison-type").value
    const rightCondition = document.getElementById("comparison-value").value
    const action = document.getElementById("action-type").value

    // check if all inputs are correct
    if (conditiontype == "") return alert("Fehlerhaft ausgefüllt: Bitte wählen Sie eine Vergleichsart aus")
    if (rightCondition == "") return alert("Fehlerhaft ausgefüllt: Bitte wählen Sie einen Vergleichswert aus")
    // TODO: check for correct datatype

    // add to trigger list
    const trigger = {
        conditiontype: conditiontype,
        rightCondition: rightCondition,
        action: action
    }
    triggers[currentIndexForPopup].push(trigger)

    // show trigger in Table
    const triggerListElement = document.getElementById(`trigger-list${currentIndexForPopup}`)
    triggerListElement.insertAdjacentHTML("beforeend",
        `<div>Wenn Feld ${conditiontype} als ${rightCondition}, dann ${action}</div>`
    )

    closePopup()
});


function submitForm() {
    // get all values
    const formName = document.getElementById("meldeformular-name").value
    const attributes = []

    for (i of rowIndexes) {
        // collect all values
        const nameField = document.getElementById(`name${i}`).value
        const dataType = document.getElementById(`datatype${i}`).value
        const required = document.getElementById(`required${i}`).checked

        // check if all values have been specified
        if (nameField == "") return alert("Bitte füllen Sie alle Namensfelder aus")
        if (dataType == "") return alert("Bitte füllen Sie alle Datentypfelder aus")
        // required can not be empty

        const attribute = {
            "name": nameField,
            "attributeType": dataType,
            "required": required,
            "trigger": triggers[i] || []
        }

        attributes.push(attribute)
    }

    // check if the values are correct
    if (formName == "" || !formName) return alert("Bitte geben Sie einen Namen für das Meldeformular ein")

    // build the final object
    const formObject = {
        "name": formName,
        "description": "Testeintrag",
        "attributes": attributes
    }

    console.log(JSON.stringify(formObject));

    // send POST request
    fetch("/admin/meldeformulare/new", {
         method: "POST",
         headers: { "Content-Type": "application/json" },
         body: JSON.stringify(formObject),
         credentials: "same-origin"   // <---- wichtig!
        })
    .then(res => alert(res))
}
document.getElementById("submit").addEventListener("click", submitForm)


function handleDatatypeChange(newValue, index) {
    // remove all triggers for that row, because they are only valid for the old datatype
    triggers[index] = [];
    document.getElementById(`trigger-list${index}`).innerHTML = ""

    const triggerElement = document.getElementById(`trigger${index}`);
    if (newValue == "REFERENCE") {
        // make "addTrigger" button invisible
        triggerElement.classList.remove("active")
    } else {
        // make "addTrigger" button visible
        triggerElement.classList.add("active")
    }

}