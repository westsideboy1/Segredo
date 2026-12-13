import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import Modal from './Modal.jsx';
import ForcaSenha from './ForcaSenha.jsx';
import Icone from './Icone.jsx';
import { copiarSegredo } from '../util/copiar.js';

const TIPOS = [
  ['MINUSCULAS', 'Minúsculas (a-z)'],
  ['MAIUSCULAS', 'Maiúsculas (A-Z)'],
  ['NUMEROS', 'Números (0-9)'],
  ['SIMBOLOS', 'Símbolos (!@#…)'],
];

export default function Gerador({ aoFechar, aoUsar, avisar, tratarErro }) {
  const [tamanho, setTamanho] = useState(20);
  const [tipos, setTipos] = useState(TIPOS.map(([tipo]) => tipo));
  const [resultado, setResultado] = useState(null);

  const gerar = useCallback(() => {
    if (tipos.length === 0) return;
    api(`/senhas/gerar?tamanho=${tamanho}&tipos=${tipos.join(',')}`).then(setResultado).catch(tratarErro);
  }, [tamanho, tipos, tratarErro]);

  useEffect(gerar, [gerar]);

  const alternar = (tipo) =>
    setTipos(tipos.includes(tipo) ? tipos.filter((t) => t !== tipo) : [...tipos, tipo]);


  return (
    <Modal titulo="Gerador de senhas" aoFechar={aoFechar}>
      <div className="senha-gerada">
        <code>{resultado?.senha ?? '—'}</code>
        <button className="botao-icone" onClick={gerar} title="Gerar outra"><Icone nome="girar" /></button>
      </div>
      <ForcaSenha avaliacao={resultado?.avaliacao} />
      <label>Tamanho: {tamanho}
        <input type="range" min="8" max="64" value={tamanho} onChange={(e) => setTamanho(Number(e.target.value))} />
      </label>
      <div className="opcoes">
        {TIPOS.map(([tipo, rotulo]) => (
          <label key={tipo} className="opcao">
            <input type="checkbox" checked={tipos.includes(tipo)} onChange={() => alternar(tipo)} />{rotulo}
          </label>
        ))}
      </div>
      <footer className="modal-rodape">
        <button className="botao-secundario" onClick={() => copiarSegredo(resultado.senha, avisar, 'Senha')} disabled={!resultado}><Icone nome="copiar" tamanho={16} /> Copiar</button>
        {aoUsar && <button className="botao-principal" onClick={() => aoUsar(resultado.senha)} disabled={!resultado}>Usar esta senha</button>}
      </footer>
    </Modal>
  );
}
