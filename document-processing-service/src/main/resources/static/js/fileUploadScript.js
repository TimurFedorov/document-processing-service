function checkForm() {
	try {
		var absoluteFileName = document.getElementById("file").value;
		if (absoluteFileName === undefined || absoluteFileName.length === 0) {
			showError('Не выбран файл');
			return false;
		}
		return true;
	} catch (err) {
		showError('Произошла ошибка:' + err.message);
	}
}

function showError(errorText) {
	document.getElementById("formErrors").innerHTML = errorText;
}

function setFileName() {
	document.getElementById("fileName").innerHTML = document.getElementById("file").files[0].name;
}