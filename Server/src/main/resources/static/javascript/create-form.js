const table = document.getElementById("table")
const rowIndexes = []
const triggers = []

addRow()

// insert new row into table after button has been clicked
document.getElementById("add-field").addEventListener("click", addRow);

function addRow(e) {
    // the list "rowIndexes" is always sorted, because the biggest number is always the last one
    // the new number is always the last one + 1
    index = rowIndexes.length == 0 ? 1 : rowIndexes[rowIndexes.length - 1] + 1
    console.log(index);

    rowIndexes.push(index)
    triggers.push()
    table.insertAdjacentHTML("beforeend", `
        <tr id="row${index}">
            <td>
                <input type="text" id="name${index}" placeholder="Name des Attributs${index}">
            </td>

            <td>
                <select name="datatype" id="datatype${index}">
                    <option value="" selected disabled style="font-style: italic;">Datentyp auswählen</option>
                    <option value="STRING">Text</option>
                    <option value="INT">Ganzzahl</option>
                    <option value="DOUBLE">Kommazahl</option>
                    <option value="DATE">Datum</option>
            </td>

            <td>
                <input type="checkbox" id="required${index}">
            </td>

            <td>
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
    console.log(rowIndexes);

}

// ----------
// POPUP
// ----------

function openPopup(index) {
    // check if the datatype for that row has been specified
    const rowDataType = document.getElementById(`datatype${index}`)
    if (rowDataType.value == "") return alert("Bitte wählen Sie für diese Zeile erst einen Datentyp aus")

    // open the popup
    const popup = document.getElementById("popup")
    popup.classList.add("active")

    // set comparison type options
    const comparisonType = document.getElementById("comparison-type")
    comparisonType.innerHTML = `<option value="" selected disabled>Vergleichsart auswählen</option>` // remove the previous options and set the default option
    switch (rowDataType.value) {
        case "STRING":
            comparisonType.innerHTML += `
                <option value="CONTAINS">Enthält</option>
                <option value="CONTAINSNOT">Enthält nicht</option>`
            break;
        case "INT":
        case "DOUBLE":
            comparisonType.innerHTML += `
                <option value="GREATER">Größer</option>
                <option value="SMALLER">Kleiner</option>
                <option value="EQUAL">Gleich</option>
                <option value="NOTEQUAL">Ungleich</option>`
            break;
        case "DATE":
            comparisonType.innerHTML += ``
            break;
    }

    // set the comparison value input field
    const comparisonValueInput = document.getElementById("comparison-value-input")
}