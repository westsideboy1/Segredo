import { useEffect, useState } from 'react';
import Modal from './Modal.jsx';
import ForcaSenha from './ForcaSenha.jsx';
import Icone from './Icone.jsx';
import { TIPOS_ITEM } from './tipos.js';
import { copiarSegredo } from '../util/copiar.js';

const ROTULOS = { url: 'Site', login: 'Login', servico: 'Serviço', quantidadeCodigos: 'Códigos' };
const SEGUNDOS_REVELADO = 20;

export default function ItemDetalhe({ item, categorias, aoFechar, aoEditar, aoExcluir, avisar }) {
  const [revelado, setRevelado] = useState(false);
  const categoria = categorias.find((c) => c.id === item.categoriaId);
  const tipo = TIPOS_ITEM[item.tipo];

  useEffect(() => {
    if (!revelado) return;
    const temporizador = setTimeout(() => setRevelado(false), SEGUNDOS_REVELADO * 1000);
    return () => clearTimeout(temporizador);
  }, [revelado]);

  return (
    <Modal titulo={item.titulo} aoFechar={aoFechar}>
      <div className="detalhe">
        <p className="etiquetas">
          <span className={`etiqueta tipo-${item.tipo.toLowerCase()}`}><Icone nome={tipo.icone} tamanho={14} /> {tipo.nome}</span>
          {categoria && <span className="etiqueta"><Icone nome="pasta" tamanho={14} /> {categoria.nome}</span>}
        </p>
        {Object.entries(item.detalhes).map(([campo, valor]) => (
          <div key={campo} className="linha-detalhe">
            <span>{ROTULOS[campo]}</span>
            <strong>{valor}</strong>
            {campo === 'login' && (
              <button className="botao-icone" onClick={() => navigator.clipboard.writeText(valor).then(() => avisar('Login copiado.'))} title="Copiar login"><Icone nome="copiar" /></button>
            )}
          </div>
        ))}
        <div className="linha-detalhe segredo">
          <span>{item.tipo === 'CREDENCIAL' ? 'Senha' : item.tipo === 'NOTA' ? 'Conteúdo' : 'Códigos'}</span>
          <pre className={revelado ? '' : 'oculto'}>{revelado ? item.segredo : '•'.repeat(12)}</pre>
          <div>
            <button className="botao-icone" onClick={() => setRevelado(!revelado)} title={revelado ? 'Esconder' : `Mostrar por ${SEGUNDOS_REVELADO} s`}>
              <Icone nome={revelado ? 'olhoFechado' : 'olho'} />
            </button>
            <button className="botao-icone" onClick={() => copiarSegredo(item.segredo, avisar, 'Segredo')} title="Copiar"><Icone nome="copiar" /></button>
          </div>
        </div>
        {revelado && <div className="contagem" style={{ animationDuration: `${SEGUNDOS_REVELADO}s` }} />}
        <ForcaSenha avaliacao={item.avaliacaoSenha} />
        <p className="data">Atualizado em {new Date(item.atualizadoEm).toLocaleString('pt-BR')}</p>
      </div>
      <footer className="modal-rodape">
        <button className="botao-perigo" onClick={aoExcluir}><Icone nome="lixeira" tamanho={16} /> Excluir</button>
        <button className="botao-principal" onClick={aoEditar}><Icone nome="lapis" tamanho={16} /> Editar</button>
      </footer>
    </Modal>
  );
}
