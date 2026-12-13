import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Modal from './Modal.jsx';
import ForcaSenha from './ForcaSenha.jsx';
import Gerador from './Gerador.jsx';
import Icone from './Icone.jsx';
import { TIPOS_ITEM } from './tipos.js';

function estadoInicial(item) {
  if (!item) return { tipo: 'CREDENCIAL', titulo: '', categoriaId: '', url: '', login: '', senha: '', texto: '', servico: '', codigos: '' };
  return {
    tipo: item.tipo,
    titulo: item.titulo,
    categoriaId: item.categoriaId ?? '',
    url: item.detalhes.url ?? '',
    login: item.detalhes.login ?? '',
    servico: item.detalhes.servico ?? '',
    senha: item.tipo === 'CREDENCIAL' ? item.segredo : '',
    texto: item.tipo === 'NOTA' ? item.segredo : '',
    codigos: item.tipo === 'CODIGOS' ? item.segredo : '',
  };
}

function montarCorpo(f) {
  const base = { tipo: f.tipo, titulo: f.titulo, categoriaId: f.categoriaId || null };
  if (f.tipo === 'CREDENCIAL') return { ...base, url: f.url, login: f.login, senha: f.senha };
  if (f.tipo === 'NOTA') return { ...base, texto: f.texto };
  return { ...base, servico: f.servico, codigos: f.codigos.split('\n').map((c) => c.trim()).filter(Boolean) };
}

export default function ItemFormulario({ item, categorias, aoFechar, aoSalvar, avisar, tratarErro }) {
  const [form, setForm] = useState(() => estadoInicial(item));
  const [mostrarSenha, setMostrarSenha] = useState(false);
  const [avaliacao, setAvaliacao] = useState(null);
  const [abrirGerador, setAbrirGerador] = useState(false);
  const [erro, setErro] = useState('');

  const alterar = (campo) => (e) => setForm({ ...form, [campo]: e.target.value });

  useEffect(() => {
    if (form.tipo !== 'CREDENCIAL' || !form.senha) {
      setAvaliacao(null);
      return;
    }
    const espera = setTimeout(() => {
      api('/senhas/avaliar', { metodo: 'POST', corpo: { senha: form.senha } }).then(setAvaliacao).catch(() => {});
    }, 400);
    return () => clearTimeout(espera);
  }, [form.tipo, form.senha]);

  async function salvar(e) {
    e.preventDefault();
    setErro('');
    try {
      const salvo = item
        ? await api(`/itens/${item.id}`, { metodo: 'PUT', corpo: montarCorpo(form) })
        : await api('/itens', { metodo: 'POST', corpo: montarCorpo(form) });
      aoSalvar(salvo);
    } catch (falha) {
      if (falha.status === 400 || falha.status === 404) setErro(falha.message);
      else tratarErro(falha);
    }
  }

  return (
    <Modal titulo={item ? 'Editar item' : 'Novo item'} aoFechar={aoFechar}>
      <form onSubmit={salvar} className="formulario">
        <div className="abas">
          {Object.entries(TIPOS_ITEM).map(([tipo, { nome, icone }]) => (
            <button key={tipo} type="button" disabled={!!item && item.tipo !== tipo}
                    className={form.tipo === tipo ? 'ativa' : ''} onClick={() => setForm({ ...form, tipo })}>
              <Icone nome={icone} tamanho={16} /> <span>{nome}</span>
            </button>
          ))}
        </div>
        <label>Título<input value={form.titulo} onChange={alterar('titulo')} required maxLength={100} placeholder="Ex.: Steam" /></label>
        <label>Categoria
          <select value={form.categoriaId} onChange={alterar('categoriaId')}>
            <option value="">Sem categoria</option>
            {categorias.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </label>

        {form.tipo === 'CREDENCIAL' && (
          <>
            <label>Site ou aplicativo<input value={form.url} onChange={alterar('url')} required placeholder="store.steampowered.com" /></label>
            <label>Login<input value={form.login} onChange={alterar('login')} required /></label>
            <label>Senha
              <div className="campo-com-botoes">
                <input type={mostrarSenha ? 'text' : 'password'} autoComplete="new-password" value={form.senha} onChange={alterar('senha')} required />
                <button type="button" className="botao-icone" onClick={() => setMostrarSenha(!mostrarSenha)} title="Mostrar ou esconder"><Icone nome={mostrarSenha ? 'olhoFechado' : 'olho'} /></button>
                <button type="button" className="botao-secundario" onClick={() => setAbrirGerador(true)}><Icone nome="raio" tamanho={16} /> Gerar</button>
              </div>
            </label>
            <ForcaSenha avaliacao={avaliacao} />
          </>
        )}
        {form.tipo === 'NOTA' && (
          <label>Conteúdo<textarea rows={6} value={form.texto} onChange={alterar('texto')} required /></label>
        )}
        {form.tipo === 'CODIGOS' && (
          <>
            <label>Serviço<input value={form.servico} onChange={alterar('servico')} required placeholder="Google" /></label>
            <label>Códigos (um por linha)<textarea rows={6} value={form.codigos} onChange={alterar('codigos')} required className="mono" /></label>
          </>
        )}
        {erro && <p className="erro">{erro}</p>}
        <footer className="modal-rodape">
          <button type="button" className="botao-secundario" onClick={aoFechar}>Cancelar</button>
          <button className="botao-principal">Salvar</button>
        </footer>
      </form>
      {abrirGerador && (
        <Gerador avisar={avisar} tratarErro={tratarErro} aoFechar={() => setAbrirGerador(false)}
                 aoUsar={(senha) => { setForm({ ...form, senha }); setMostrarSenha(true); setAbrirGerador(false); }} />
      )}
    </Modal>
  );
}
