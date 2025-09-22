const table = document.getElementById("table")


// insert new row into table after button has been clicked
document.getElementById("add-field").addEventListener("click", (e) => {
    table.insertAdjacentHTML("beforeend", `
        <tr>
            <td><input type="text"></td>
            <td></td>
            <td><input type="checkbox"></td>
            <td></td>
            <td></td>
        </tr>
        `)
});