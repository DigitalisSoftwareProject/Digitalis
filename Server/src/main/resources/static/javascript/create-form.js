const table = document.getElementById("table")
const rowIndexes = []
const triggers = []


// insert new row into table after button has been clicked
document.getElementById("add-field").addEventListener("click", (e) => {
    index = 1
    rowIndexes.push(index)
    triggers.push()
    table.insertAdjacentHTML("beforeend", `
        <tr id="row${index}">
            <td>
                <input type="text" id="name${index}">
            </td>

            <td>
                <select name="datatype" id="datatype${index}">
                    <option value="STRING">Text</option>
                    <option value="INT">Ganzzahl</option>
                    <option value="DOUBLE">Kommazahl</option>
                    <option value="DATE">Datum</option>
            </td>

            <td>
                <input type="checkbox" id="required${index}">
            </td>

            <td>
                <button onclick="addTrigger(${index}">Trigger hinzufügen</button>
            </td>

            <td>
                <button onclick="removeRow(${index}")>entfernen</button>
            </td>
        </tr>
        `)
});