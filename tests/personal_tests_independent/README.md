# Testes pessoais independentes

Esta suite contém 100 testes black-box baseados no enunciado e nos formatos
observáveis dos testes públicos. Os resultados esperados não foram gerados
pela implementação.

Cada teste tem:

- `I-NNN.in`: entrada do utilizador;
- `I-NNN.import`: estado inicial opcional;
- `I-NNN.expect`: verificações da saída.

Em `I-NNN.expect`, uma linha iniciada por `+` exige que o texto apareça na
saída; uma linha iniciada por `-` exige que o texto não apareça.

Executar a suite a partir da raiz do projeto:

```sh
./tests/runtests.sh
```

Os testes cobrem datas, produtos, empresas, clientes, inventário, pesquisa,
imports, IDs desconhecidos, validação de entradas e preservação de estado
após operações inválidas.
