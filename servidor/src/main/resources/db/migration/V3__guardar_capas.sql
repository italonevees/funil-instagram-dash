-- Caminho da imagem de capa, guardada no próprio servidor.
-- Os links de imagem do Instagram vencem, então a coleta precisa salvar uma cópia.
-- Nulo significa "sem capa": a tela mostra o título no lugar.
alter table conteudos add column capa text;
