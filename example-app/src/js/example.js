import { googleAdmod } from 'capacitor-admob';

window.testEcho = () => {
    const inputValue = document.getElementById("echoInput").value;
    googleAdmod.echo({ value: inputValue })
}
