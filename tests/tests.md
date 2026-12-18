# Testes pessoais independentes

Os testes são executados por `./tests/runtests.sh`. Cada teste é um cenário
isolado: `I-NNN.in` contém a entrada, `I-NNN.import` contém o estado inicial
opcional e `I-NNN.expect` contém as expectativas black-box. Em `.expect`, `+`
significa que o texto tem de aparecer e `-` significa que não pode aparecer.
Uma linha `@ORDER:primeiro<<<segundo` exige que `primeiro` apareça antes de
`segundo` na saída.

## Data e menu principal

1. Avança 1 dia e confirma a data 2.
2. Avança 2 dias e confirma a data 3.
3. Avança 7 dias e confirma a data 8.
4. Avança 31 dias e confirma a data 32.
5. Avança 365 dias e confirma a data 366.
6. Tenta avançar 0 dias e confirma a data inalterada.
7. Avança 10 dias e confirma a data 11.
8. Avança 40 dias e confirma a data 41.
9. Avança 100 dias e confirma a data 101.
10. Avança 999 dias e confirma a data 1000.

## Registo de produtos

11. Regista produto nacional alimentar com preço 1 e prazo 0.
12. Regista produto nacional eletrónico com preço 500 e prazo 10.
13. Regista produto nacional de vestuário com prazo 365.
14. Regista produto importado com país e taxa alfandegária decimal.
15. Regista produto importado com taxa alfandegária zero.
16. Rejeita produto nacional com nome vazio.
17. Rejeita produto com preço base zero.
18. Rejeita produto com preço base negativo.
19. Rejeita produto com prazo de entrega negativo.
20. Rejeita produto importado com país vazio.
21. Rejeita produto importado com taxa alfandegária negativa.
22. Rejeita produto importado sem país válido.
23. Rejeita tipo de produto desconhecido.
24. Rejeita categoria vazia.
25. Confirma que um registo inválido não cria produto.

## Consulta e pesquisa de produtos

26. Mostra o produto nacional importado do ficheiro.
27. Mostra o produto importado importado do ficheiro.
28. Tenta mostrar produto com ID inexistente.
29. Lista produtos por ordem crescente de ID.
30. Pesquisa por nome sem distinção entre maiúsculas e minúsculas.
31. Repete a pesquisa por nome usando maiúsculas.
32. Pesquisa por categoria eletrónica.
33. Pesquisa por país de origem.
34. Pesquisa sem resultados e confirma que não aparecem produtos.
35. Pesquisa por categoria de vestuário.

## Registo e consulta de empresas

36. Regista uma empresa sem import e confirma ID 1.
37. Rejeita empresa com nome vazio.
38. Regista duas empresas com o mesmo nome e confirma IDs distintos.
39. Mostra a primeira empresa importada.
40. Tenta mostrar empresa com ID inexistente.
41. Lista todas as empresas importadas.
42. Mostra os produtos disponibilizados pela empresa 1.
43. Mostra os produtos disponibilizados pela empresa 2.
44. Consulta uma empresa sem clientes e confirma ausência de clientes.
45. Regista empresa com estado inicial importado e confirma criação.

## Registo e consulta de clientes

46. Regista cliente válido e confirma o email como identificador.
47. Regista cliente e tenta consultá-lo pelo email.
48. Rejeita cliente com nome vazio.
49. Rejeita cliente com email vazio.
50. Rejeita segundo cliente com email já usado.
51. Tenta mostrar cliente inexistente.
52. Lista clientes numa instalação vazia.
53. Lista clientes importados.
54. Consulta notificações de cliente importado sem notificações.
55. Regista clientes com o mesmo nome e confirma ordenação por email.

## Alterações de inventário

56. Acrescenta stock a produto existente e altera o factor de preço.
57. Atualiza factor sem alterar quantidade.
58. Remove exatamente todo o stock de um produto.
59. Rejeita redução que deixaria stock negativo.
60. Rejeita factor multiplicativo zero.
61. Rejeita factor multiplicativo negativo.
62. Rejeita empresa inexistente.
63. Rejeita produto inexistente.
64. Mostra produto com stock inicial da empresa 1.
65. Mostra produto com stock inicial da empresa 2.
66. Tenta remover todo o stock do produto 1 da empresa 2.
67. Tenta remover todo o stock do produto 3 da empresa 2.
68. Consulta produtos de empresa inexistente.
69. Consulta produtos de empresa válida sem produto indicado.
70. Disponibiliza produto ainda não fornecido pela empresa.

## Import, persistência e combinações básicas

71. Tenta abrir ficheiro inexistente e exige erro de abertura.
72. Mostra a data inicial sem alterações.
73. Avança a data cinco dias.
74. Abre import e consulta empresas e produtos.
75. Abre import e consulta produtos e empresas em sequência.
76. Abre import e consulta clientes e empresas em sequência.
77. Abre import e pesquisa produto importado.
78. Consulta inventário e depois produtos no mesmo estado.
79. Avança a data duas vezes em sequência.
80. Abre os menus de empresas, produtos e clientes antes de sair.

## Cenários combinados

81. Regista dois produtos e confirma IDs, nomes e listagem.
82. Regista produto importado e consulta-o imediatamente.
83. Tenta registar produto inválido e confirma que o ID 1 não é criado.
84. Pesquisa o mesmo produto antes e depois de uma consulta sem resultados.
85. Pesquisa por origem e depois por nome no mesmo estado.
86. Regista duas empresas, mostra a primeira e confirma a sequência de IDs.
87. Regista três empresas e verifica a listagem completa.
88. Lista empresas importadas e mostra uma empresa específica.
89. Mostra produtos da empresa importada e depois a empresa.
90. Consulta clientes da empresa importada sem notificações.
91. Regista dois clientes com nomes iguais e verifica ambos.
92. Regista cliente, consulta-o e confirma a informação apresentada.
93. Rejeita nome de cliente formado apenas por espaço.
94. Lista clientes importados e consulta um deles.
95. Consulta notificações e volta a listar clientes.
96. Aumenta stock da empresa 1 e confirma a nova quantidade.
97. Reduz stock até zero e confirma a remoção da disponibilidade.
98. Rejeita redução negativa e confirma que não é anunciada remoção.
99. Disponibiliza produto numa empresa diferente da original.
100. Aumenta stock e confirma a linha de inventário atualizada.

## Testes de carga e desempenho

101. Regista 25 produtos e lista o catálogo completo.
102. Regista 50 produtos e lista o catálogo completo.
103. Regista 75 produtos e lista o catálogo completo.
104. Regista 100 produtos e lista o catálogo completo.
105. Regista 150 produtos e lista o catálogo completo.
106. Regista 25 empresas e consulta a última empresa.
107. Regista 50 empresas e consulta a última empresa.
108. Regista 75 empresas e consulta a última empresa.
109. Regista 100 empresas e consulta a última empresa.
110. Regista 150 empresas e consulta a última empresa.
111. Regista 25 clientes e consulta o último cliente.
112. Regista 50 clientes e consulta o último cliente.
113. Regista 75 clientes e consulta o último cliente.
114. Regista 100 clientes e consulta o último cliente.
115. Regista 150 clientes e consulta o último cliente.
116. Executa 25 alterações de inventário consecutivas.
117. Executa 50 alterações de inventário consecutivas.
118. Executa 75 alterações de inventário consecutivas.
119. Executa 100 alterações de inventário consecutivas.
120. Executa 150 alterações de inventário consecutivas.
121. Regista `Zed` com email `a@example.com` e `Alpha` com email
     `z@example.com`; exige que `Alpha` apareça primeiro, provando a ordenação
     lexicográfica pelo nome e não pelo email.

## 30 testes privados adaptados

122. Abre e fecha sequencialmente os quatro menus de gestão.
123. Verifica as listagens vazias de empresas, produtos e clientes.
124. Importa um estado completo e lista empresas, produtos e clientes.
125. Tenta abrir um ficheiro inexistente.
126. Testa nomes de empresa duplicados sem distinção entre maiúsculas e minúsculas.
127. Testa emails de cliente duplicados sem distinção entre maiúsculas e minúsculas.
128. Testa nomes de produto duplicados sem distinção entre maiúsculas e minúsculas.
129. Regista produto nacional e importado e consulta ambos.
130. Consulta IDs inexistentes nos menus de empresas, produtos e clientes.
131. Rejeita um produto inválido e confirma que o registo seguinte recebe ID 1.
132. Pesquisa produto por nome ignorando maiúsculas e minúsculas.
133. Pesquisa produto por categoria ignorando maiúsculas e minúsculas.
134. Pesquisa produto importado pela origem.
135. Lista o inventário positivo de uma empresa importada.
136. Faz a empresa começar a disponibilizar um produto novo.
137. Remove exatamente todo o stock e confirma que deixa de aparecer.
138. Rejeita uma redução que criaria stock negativo.
139. Rejeita um factor multiplicativo negativo.
140. Verifica ordenação de três clientes por nome, não por email.
141. Verifica o desempate de clientes com o mesmo nome pelo email.
142. Regista vários produtos e consulta-os na mesma sessão.
143. Confirma que IDs de produtos continuam depois de um import.
144. Confirma o preço recomendado nacional quando o stock total é elevado.
145. Consulta várias entidades importadas em sequência.
146. Exercita a opção Guardar ficheiro sem associação inicial.
147. Mantém o estado registado quando uma abertura falha.
148. Avança a data várias vezes e consulta cada resultado.
149. Percorre todos os menus depois de importar um estado completo.
150. Faz uma pesquisa sem resultados e depois uma pesquisa válida.
151. Rejeita uma alteração de inventário e mantém o menu operacional.

## Testes de datas e serialização

Os testes de reabertura são deliberadamente executados em pares: o primeiro
guarda um ficheiro e o seguinte começa sem `import`, abrindo esse ficheiro.
Assim, não podem passar apenas porque o estado permaneceu em memória. Devem ser
executados pela suite completa, pela ordem numérica.

152. Avança um dia e confirma a data 2.
153. Avança dez dias e confirma a data 11.
154. Faz dois avanços consecutivos e confirma a data acumulada.
155. Consulta a data inicial e testa um avanço de 365 dias.
156. Faz três avanços unitários na mesma sessão.
157. Testa um avanço de 30 dias.
158. Tenta guardar uma aplicação sem ficheiro associado e verifica o pedido de nome.
159. Guarda um produto nacional num ficheiro.
160. Abre o ficheiro criado no teste anterior sem importar estado inicial.
161. Guarda um cliente num ficheiro.
162. Abre o ficheiro do cliente sem importar estado inicial.
163. Guarda uma empresa com inventário num ficheiro.
164. Abre o ficheiro da empresa e confirma o inventário persistido.
165. Guarda empresa, cliente e produto num único ficheiro.
166. Abre o estado combinado sem importar dados iniciais.
167. Guarda produtos nacionais e importados num ficheiro.
168. Abre o ficheiro e confirma ambos os tipos de produto.
169. Regista cliente e produto localmente e guarda-os.
170. Abre o ficheiro criado no teste anterior e lista cliente e produto.
171. Avança a data e guarda um estado completo.
172. Abre o estado criado no teste anterior e confirma a data persistida.

## Compras, cabaz e robustez

173. Efetua compra com cliente e empresa válidos; confirma a abertura do Menu de Cabaz e sai com 0.
174. Tenta efetuar compra com cliente inexistente e confirma o lançamento de UnknownClientKeyException.
175. Tenta efetuar compra com cliente existente mas empresa inexistente e confirma UnknownCompanyKeyException.
176. Tenta efetuar compra com cliente e empresa ambos inexistentes e valida que o cliente é reportado primeiro.
177. Confirma que a criação de um cabaz marca o estado como dirty (pergunta Guardar antes de fechar ao abrir).
178. Efetua compra criando cabaz e guarda o estado num ficheiro.
179. Abre o ficheiro anterior sem import e retoma a compra no mesmo cabaz sem duplicações ou nova marcação de alteração.
180. Efetua compras pelo mesmo cliente em duas empresas distintas, mantendo cabazes independentes.
181. Guarda aplicação sem alterações num ficheiro já associado, confirmando operação silenciosa e idempotente.
182. Executa Abrir com alterações pendentes, confirma salvar (s), introduz nome e guarda antes de tentar abrir.
183. Reabre o ficheiro guardado no teste anterior e confirma que os dados foram persistidos.
184. Executa pesquisa de produtos com critério não reconhecido, confirmando robustez do menu.
185. Altera inventário de produto existente com novo multiplicador e confirma a listagem atualizada com impostos.

## Entrega Final: Encomendas, Cabaz e Notificações

186. Fluxo completo de compra (`PRAZO`, `EXPRESSO`, `EMBRULHO`): mostrar cabaz, finalizar compra, confirmar reinício do cabaz, stock deduzido e valor gasto do cliente.
187. Visibilidade dinâmica do Menu de Cabaz sem tarifas `RATE` registadas (oculta opções 4 e 6 mesmo com artigos).
188. Visibilidade dinâmica da opção 6 (`Finalizar compra`) com tarifas `RATE` registadas ao adicionar e remover o último artigo.
189. Adição de serviços adicionais antes da modalidade (`SEM TRANSPORTE+serviço`) e ordem inversa de adição mantida após escolha de modalidade.
190. Serviços adicionais repetidos (`EMBRULHO` 2x + `CARTAO_OFERTA`) com acumulação de custo e atraso em todas as encomendas de uma compra `PRAZO`.
191. Tentativa de adicionar produto não disponibilizado pela empresa lança `ProductNotSuppliedException`.
192. Tentativa de adicionar produto com stock 0 na empresa (ausente do cabaz) lança `ProductNotSuppliedException`.
193. Delta nulo ou negativo sobre produto ausente do cabaz mostra mensagem `productNotInBasket`.
194. Adição inicial acima do inventário da empresa mostra `notEnoughInventory` e mantém o cabaz vazio.
195. Incremento de linha existente acima do inventário disponível mostra `notEnoughInventory` e preserva a quantidade anterior.
196. Regra de inventário de 7 de Dezembro (§1.4): após quebra de stock para 3 com 8 no cabaz, redução parcial para 6 falha e redução para 3 tem sucesso.
197. Quebra total de stock para 0 mantém menu aberto após `NotEnoughInventoryException` no checkout, rejeita redução parcial e aceita remoção total permitindo finalizar outro artigo.
198. Remoção de linha com delta negativo grande (`resultingQuantity < 0`) remove o produto com mensagem de remoção.
199. Refleção dinâmica de alterações de multiplicador no cabaz versus congelamento do preço unitário na compra finalizada.
200. Produto nacional que atravessa o limiar global `< 100` no checkout fixa preço anterior à dedução de inventário.
201. Fronteira do custo de processamento: encomenda de `50.00` paga `5.00` e encomenda de `50.01` paga `0.00`.
202. Custo de processamento por encomenda em `PRAZO` (`<= 50` em cada parte) versus `UNICA` (`> 50` no total).
203. Cálculo da data de entrega `UNICA`: `dataActual + max(prazoProduto) + diasModalidade + sum(diasServicos)`.
204. Divisão `PRAZO` de 4 artigos com cálculo da média e dois grupos (`< média` e `>= média`) ordenada por data e primeiro produto.
205. Divisão `PRAZO` quando todos os artigos têm prazo igual produz apenas uma encomenda sem grupos vazios.
206. Ordenação de linhas por ID ascendente dentro de cada encomenda e ordenação de encomendas por data de entrega.
207. `Mostrar compra` valida `UnknownPurchaseKeyException` em IDs inválidos e mostra detalhe completo em ID válido.
208. `Mostrar todas as compras` lista compras de vários clientes e empresas por ordem crescente de ID.
209. `Mostrar clientes de uma empresa` valida `UnknownCompanyKeyException` em IDs de empresa inexistentes.
210. Clientes da empresa não são registados ao abrir/editar cabaz, mas apenas após `Finalizar compra`.
211. `Mostrar clientes de uma empresa` ordena por email case-insensitive sem duplicados após múltiplas compras e acumula gasto global do cliente.
212. `Mostrar notificações de cliente` valida `UnknownClientKeyException` em emails desconhecidos.
213. Geração diária de notificações (`ENTREGA_AMANHA` na véspera, `ENTREGUE` no dia de entrega, sem repetições posteriores).
214. Salto temporal multi-dia gera ambas as notificações `ENTREGA_AMANHA` e `ENTREGUE` por ordem cronológica.
215. Salto temporal sobre compra `PRAZO` com múltiplas encomendas gera notificações cronologicamente dia a dia.
216. Formatação de notificação multi-produto ordena IDs separados por vírgula e preserva descrição de transporte com serviços.
217. Leitura única de notificações: segunda consulta imediata ao cliente devolve lista vazia.
218. Pesquisa case-insensitive de email em consulta, compras, notificações e listagem de clientes da empresa.
219. `Avançar data` com valor `0` ou negativo não avança o relógio nem gera ou duplica notificações.
220. Cabazes independentes por par `(cliente, empresa)`: checkout limpa apenas o par finalizado mantendo os restantes intactos.
221. Troca entre estratégias (`PRAZO`/`UNICA`) e modalidades (`NORMAL`/`EXPRESSO`) antes do checkout reflete-se no cabaz e compra final.
222. Persistência Parte 1: guarda compras, cabazes pendentes com serviços, notificações pendentes e tarifas.
223. Persistência Parte 2: abre estado guardado sem import, valida compra, notificações, retoma do cabaz, `_nextPurchaseId` e avanço de data seguinte.
224. Consumo de notificações marca estado como modificado (`_changed = true`), pedindo gravação ao abrir outro ficheiro.
225. Modalidade customizada (`RATE:DRONE`) combinada com produtos importados (`ALIMENTAR`, `ELECTRONICA`) e nacionais numa compra `PRAZO`.
226. Fronteira IEEE-754 de `50.00 €` com três artigos (`13.80 + 18.60 + 17.60 = 50.00000000000001` em `double`) paga `5.00 €` de custo de processamento.

Estes testes não definem um limite artificial de tempo. O runner mostra a
duração de cada caso em milissegundos para permitir comparar regressões de
desempenho entre versões.

## Visualização de diferenças

Depois de executar a suite, usa `./tests/showdiffs_personal.sh` para mostrar
os detalhes dos testes que falharam. Os ficheiros `.diff` ficam em
`tests/personal_tests_independent`.
