import { useState } from 'react';
import Modal from './Modal.jsx';
import ForcaSenha from './ForcaSenha.jsx';
import { TIPOS_ITEM } from './tipos.js';

const ROTULOS = { url: 'Site', login: 'Login', servico: 'Serviço', quantidadeCodigos: 'Quantidade de códigos' };

export default function ItemDetalhe({ item, categorias, aoFechar, aoEditar, aoExcluir, avisar }) {
  const [revelado, setRevelado] = useState(false);
  const categoria = categorias.find((c) => c.id === item.categoriaId);

  async function copiar(texto, rotulo) {
    await navigator.clipboard.writeText(texto);
    avisar(`${rotulo} copiado.`);
  }

  return (
    <Modal titulo={`${TIPOS_ITEM[item.tipo].icone} ${item.titulo}`} aoFechar={aoFechar}>
      <div className="detalhe">
        <p className="etiquetas">
          <span className="etiqueta">{TIPOS_ITEM[item.tipo].nome}</span>
          {categoria && <span className="etiqueta">{categoria.nome}</span>}
        </p>
        {Object.entries(item.detalhes).map(([campo, valor]) => (
          <div key={campo} className="linha-detalhe">
            <span>{ROTULOS[campo]}</span>
            <strong>{valor}</strong>
            {campo === 'login' && <button className="botao-icone" onClick={() => copiar(valor, 'Login')} title="Copiar">⧉</button>}
          </div>
        ))}
        <div className="linha-detalhe segredo">
          <span>{item.tipo === 'CREDENCIAL' ? 'Senha' : item.tipo === 'NOTA' ? 'Conteúdo' : 'Códigos'}</span>
          <pre className={revelado ? '' : 'oculto'}>{revelado ? item.segredo : '••••••••••••'}</pre>
          <div>
            <button className="botao-icone" onClick={() => setRevelado(!revelado)} title="Mostrar ou esconder">{revelado ? '🙈' : '👁'}</button>
            <button className="botao-icone" onClick={() => copiar(item.segredo, 'Segredo')} title="Copiar">⧉</button>
          </div>
        </div>
        <ForcaSenha avaliacao={item.avaliacaoSenha} />
        <p className="data">Atualizado em {new Date(item.atualizadoEm).toLocaleString('pt-BR')}</p>
      </div>
      <footer className="modal-rodape">
        <button className="botao-perigo" onClick={aoExcluir}>Excluir</button>
        <button className="botao-principal" onClick={aoEditar}>Editar</button>
      </footer>
    </Modal>
  );
}
