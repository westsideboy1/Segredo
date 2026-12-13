import { useCallback, useEffect, useMemo, useState } from 'react';
import { api } from '../api.js';
import ItemFormulario from './ItemFormulario.jsx';
import ItemDetalhe from './ItemDetalhe.jsx';
import Gerador from './Gerador.jsx';
import { TIPOS_ITEM } from './tipos.js';

export default function Cofre({ usuario, avisar, tratarErro, aoBloquear, aoSair }) {
  const [itens, setItens] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [filtro, setFiltro] = useState(null);
  const [busca, setBusca] = useState('');
  const [novaCategoria, setNovaCategoria] = useState('');
  const [aberto, setAberto] = useState(null);
  const [editando, setEditando] = useState(undefined);
  const [gerador, setGerador] = useState(false);

  const carregar = useCallback(() => {
    Promise.all([api('/itens'), api('/categorias')])
      .then(([listaItens, listaCategorias]) => { setItens(listaItens); setCategorias(listaCategorias); })
      .catch(tratarErro);
  }, [tratarErro]);

  useEffect(carregar, [carregar]);

  const visiveis = useMemo(() => itens.filter((item) =>
    (filtro === null || item.categoriaId === filtro) &&
    (item.titulo + ' ' + item.resumo).toLowerCase().includes(busca.toLowerCase())), [itens, filtro, busca]);

  async function abrir(id) {
    try { setAberto(await api(`/itens/${id}`)); } catch (falha) { tratarErro(falha); }
  }

  async function bloquear() {
    await api('/cofre/bloquear', { metodo: 'POST' }).catch(tratarErro);
    aoBloquear();
  }

  async function criarCategoria(e) {
    e.preventDefault();
    try {
      await api('/categorias', { metodo: 'POST', corpo: { nome: novaCategoria } });
      setNovaCategoria('');
      carregar();
    } catch (falha) { tratarErro(falha); }
  }

  async function excluirCategoria(categoria) {
    if (!confirm(`Excluir a categoria "${categoria.nome}"? Os itens dela continuam no cofre, sem categoria.`)) return;
    try {
      await api(`/categorias/${categoria.id}`, { metodo: 'DELETE' });
      if (filtro === categoria.id) setFiltro(null);
      carregar();
    } catch (falha) { tratarErro(falha); }
  }

  async function excluirItem() {
    if (!confirm(`Excluir "${aberto.titulo}" definitivamente?`)) return;
    try {
      await api(`/itens/${aberto.id}`, { metodo: 'DELETE' });
      setAberto(null);
      avisar('Item excluído.');
      carregar();
    } catch (falha) { tratarErro(falha); }
  }

  function aoSalvar(salvo) {
    setEditando(undefined);
    setAberto(salvo);
    avisar(salvo.avaliacaoSenha?.forca === 'FRACA' ? 'Salvo. Atenção: essa senha é fraca.' : 'Item salvo no cofre.',
      salvo.avaliacaoSenha?.forca === 'FRACA' ? 'alerta' : 'ok');
    carregar();
  }

  const contar = (categoriaId) => itens.filter((i) => i.categoriaId === categoriaId).length;

  return (
    <div className="layout">
      <aside className="lateral">
        <div className="marca">🔐 Segredo</div>
        <nav>
          <button className={filtro === null ? 'ativa' : ''} onClick={() => setFiltro(null)}>
            Todos os itens <span className="contador">{itens.length}</span>
          </button>
          <h3>Categorias</h3>
          {categorias.map((c) => (
            <div key={c.id} className="categoria">
              <button className={filtro === c.id ? 'ativa' : ''} onClick={() => setFiltro(c.id)}>
                {c.nome} <span className="contador">{contar(c.id)}</span>
              </button>
              <button className="botao-icone pequeno" onClick={() => excluirCategoria(c)} title="Excluir categoria">✕</button>
            </div>
          ))}
          <form onSubmit={criarCategoria} className="nova-categoria">
            <input placeholder="+ Nova categoria" value={novaCategoria} onChange={(e) => setNovaCategoria(e.target.value)} maxLength={50} required />
          </form>
        </nav>
        <button className="botao-secundario largo" onClick={() => setGerador(true)}>⚡ Gerador de senhas</button>
      </aside>

      <main className="principal">
        <header className="topo">
          <input className="busca" placeholder="Buscar no cofre…" value={busca} onChange={(e) => setBusca(e.target.value)} />
          <button className="botao-principal" onClick={() => setEditando(null)}>+ Novo item</button>
          <button className="botao-secundario" onClick={bloquear} title="Bloquear cofre">🔒 Bloquear</button>
          <div className="usuario">
            <span>{usuario.nome}</span>
            <button className="botao-texto" onClick={aoSair}>Sair</button>
          </div>
        </header>

        {visiveis.length === 0 ? (
          <div className="vazio">
            <p className="cadeado">🗝️</p>
            <p>{itens.length === 0 ? 'Seu cofre está vazio. Adicione sua primeira senha.' : 'Nenhum item encontrado.'}</p>
          </div>
        ) : (
          <section className="grade">
            {visiveis.map((item) => (
              <button key={item.id} className="cartao-item" onClick={() => abrir(item.id)}>
                <span className={`icone-tipo tipo-${item.tipo.toLowerCase()}`}>{TIPOS_ITEM[item.tipo].icone}</span>
                <span className="texto-item">
                  <strong>{item.titulo}</strong>
                  <small>{item.resumo}</small>
                </span>
                {item.categoriaNome && <span className="etiqueta">{item.categoriaNome}</span>}
              </button>
            ))}
          </section>
        )}
      </main>

      {aberto && editando === undefined && (
        <ItemDetalhe item={aberto} categorias={categorias} avisar={avisar}
                     aoFechar={() => setAberto(null)} aoEditar={() => setEditando(aberto)} aoExcluir={excluirItem} />
      )}
      {editando !== undefined && (
        <ItemFormulario item={editando} categorias={categorias} avisar={avisar} tratarErro={tratarErro}
                        aoFechar={() => setEditando(undefined)} aoSalvar={aoSalvar} />
      )}
      {gerador && <Gerador avisar={avisar} tratarErro={tratarErro} aoFechar={() => setGerador(false)} />}
    </div>
  );
}
