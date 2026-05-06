async function iniciarStream() {

    const response = await fetch("/api/stream/registros");

    const reader = response.body.getReader();

    const decoder = new TextDecoder();

    let buffer = "";

    let contador = 0;



    while (true) {

        const { done, value } = await reader.read();

        if (done) break;



        buffer += decoder.decode(value, { stream: true });



        // TODO: processar linhas completas no buffer

        // Dica: separar por "\n", manter a última linha incompleta no buffer

        // Para cada linha completa: fazer JSON.parse() e exibir na tela

    }

}

async function iniciarStreamTexto() {
    // Pegando a div ou span onde o texto vai aparecer
    const elementoTexto = document.getElementById("texto-resultado");
    elementoTexto.innerText = "";

    const response = await fetch("/api/stream/texto"); // ou passe ?prompt=SeuTexto
    const reader = response.body.getReader();
    const decoder = new TextDecoder("utf-8");

    while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        // O value chega como Uint8Array, o decoder transforma no pedaço da string
        const pedacoTexto = decoder.decode(value, { stream: true });

        // Concatena direto no HTML para criar o efeito de digitação
        elementoTexto.innerText += pedacoTexto;
    }
}