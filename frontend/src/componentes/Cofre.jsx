import { useCallback, useEffect, useMemo, useState } from 'react';
import { api } from '../api.js';
import ItemFormulario from './ItemFormulario.jsx';
import ItemDetalhe from './ItemDetalhe.jsx';
import Gerador from './Gerador.jsx';
import Perfil from './Perfil.jsx';
import Marca from './Marca.jsx';
import Avatar from './Avatar.jsx';
import Icone from './Icone.jsx';
import { TIPOS_ITEM } from './tipos.js';

export default function Cofre({ usuario, setUsuario, avisar, tratarErro, tema, alternarTema, aoBloquear, aoSair, aoExcluirConta }) {
  const [itens, setItens] = useState(null);
  const [categorias, setCategorias] = useState([]);
  const [filtro, setFiltro] = useState(null);
  const [busca, setBusca] = useState('');
  const [novaCategoria, setNovaCategoria] = useState('');
  const [aberto, setAberto] = useState(null);
  const [editando, setEditando] = useState(undefined);
  const [gerador, setGerador] = useState(false);
  const [perfil, setPerfil] = useState(false);
  const [menu, setMenu] = useState(false);

  const carregar = useCallback(() => {
    Promise.all([api('/itens'), api('/categorias')])
      .then(([listaItens, listaCategorias]) => { setItens(listaItens); setCategorias(listaCategorias); })
      .catch(tratarErro);
  }, [tratarErro]);

  useEffect(carregar, [carregar]);

  const visiveis = useMemo(() => (itens ?? []).filter((item) =>
    (filtro === null || item.categoriaId === filtro) &&
    (item.titulo + ' ' + item.resumo).toLowerCase().includes(busca.toLowerCase())), [itens, filtro, busca]);

  const contarTipo = (tipo) => (itens ?? []).filter((i) => i.tipo === tipo).length;
  const contarCategoria = (id) => (itens ?? []).filter((i) => i.categoriaId === id).length;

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
    const fraca = salvo.avaliacaoSenha?.forca === 'FRACA';
    setEditando(undefined);
    setAberto(salvo);
    avisar(fraca ? 'Salvo. Atenção: essa senha é fraca.' : 'Item salvo no cofre.', fraca ? 'alerta' : 'ok');
    carregar();
  }

  const nomeFiltro = filtro === null ? 'Todos os itens' : categorias.find((c) => c.id === filtro)?.nome;

  return (
    <div className="layout">
      <aside className="lateral">
        <Marca />
        <nav>
          <button className={filtro === null ? 'ativa' : ''} onClick={() => setFiltro(null)}>
            <Icone nome="grade" /> <span>Todos os itens</span> <span className="contador">{itens?.length ?? 0}</span>
          </button>
          <h3>Categorias</h3>
          {categorias.map((c) => (
            <div key={c.id} className="categoria">
              <button className={filtro === c.id ? 'ativa' : ''} onClick={() => setFiltro(c.id)}>
                <Icone nome="pasta" /> <span>{c.nome}</span> <span className="contador">{contarCategoria(c.id)}</span>
              </button>
              <button className="botao-icone pequeno" onClick={() => excluirCategoria(c)} title="Excluir categoria"><Icone nome="fechar" tamanho={14} /></button>
            </div>
          ))}
          <form onSubmit={criarCategoria} className="nova-categoria">
            <input placeholder="+ Nova categoria" value={novaCategoria} onChange={(e) => setNovaCategoria(e.target.value)} maxLength={50} required />
          </form>
        </nav>
        <button className="botao-secundario largo" onClick={() => setGerador(true)}><Icone nome="raio" /> Gerador de senhas</button>
      </aside>

      <main className="principal">
        <header className="topo">
          <div className="marca-movel"><Marca /></div>
          <label className="busca">
            <Icone nome="busca" />
            <input placeholder="Buscar no cofre…" value={busca} onChange={(e) => setBusca(e.target.value)} aria-label="Buscar" />
          </label>
          <button className="botao-principal so-desktop" onClick={() => setEditando(null)}><Icone nome="mais" /> Novo item</button>
          <button className="botao-icone so-desktop" onClick={bloquear} title="Bloquear cofre"><Icone nome="cadeado" /></button>
          <button className="botao-icone" onClick={alternarTema} title={tema === 'escuro' ? 'Tema claro' : 'Tema escuro'}>
            <Icone nome={tema === 'escuro' ? 'sol' : 'lua'} />
          </button>
          <div className="menu-usuario">
            <button className="botao-avatar" onClick={() => setMenu(!menu)} aria-label="Menu do usuário"><Avatar nome={usuario.nome} /></button>
            {menu && (
              <div className="menu" onMouseLeave={() => setMenu(false)}>
                <div className="menu-cabecalho"><strong>{usuario.nome}</strong><small>{usuario.email}</small></div>
                <button onClick={() => { setPerfil(true); setMenu(false); }}><Icone nome="usuario" /> Meu perfil</button>
                <button onClick={aoSair}><Icone nome="sair" /> Sair</button>
              </div>
            )}
          </div>
        </header>

        <section className="boas-vindas">
          <div>
            <h1>Olá, {usuario.nome.split(' ')[0]}</h1>
            <p>{nomeFiltro} · {visiveis.length} {visiveis.length === 1 ? 'item' : 'itens'}</p>
          </div>
          <div className="resumo-tipos">
            {Object.entries(TIPOS_ITEM).map(([tipo, { nome, icone }]) => (
              <span key={tipo} className={`chip-tipo tipo-${tipo.toLowerCase()}`} title={nome}>
                <Icone nome={icone} tamanho={15} /> {contarTipo(tipo)}
              </span>
            ))}
          </div>
        </section>

        <div className="chips-categorias">
          <button className={filtro === null ? 'ativa' : ''} onClick={() => setFiltro(null)}>Todos</button>
          {categorias.map((c) => (
            <button key={c.id} className={filtro === c.id ? 'ativa' : ''} onClick={() => setFiltro(c.id)}>{c.nome}</button>
          ))}
          <form onSubmit={criarCategoria}>
            <input placeholder="+ Categoria" value={novaCategoria} onChange={(e) => setNovaCategoria(e.target.value)} maxLength={50} required />
          </form>
        </div>

        {itens === null ? (
          <section className="grade">{[1, 2, 3].map((n) => <div key={n} className="cartao-item esqueleto" />)}</section>
        ) : visiveis.length === 0 ? (
          <div className="vazio">
            <span className="vazio-icone"><Icone nome={itens.length === 0 ? 'escudo' : 'busca'} tamanho={34} /></span>
            <h2>{itens.length === 0 ? 'Seu cofre está vazio' : 'Nada encontrado'}</h2>
            <p>{itens.length === 0 ? 'Guarde sua primeira senha, nota ou código de recuperação.' : 'Tente outra busca ou outra categoria.'}</p>
            {itens.length === 0 && <button className="botao-principal" onClick={() => setEditando(null)}><Icone nome="mais" /> Adicionar item</button>}
          </div>
        ) : (
          <section className="grade">
            {visiveis.map((item) => (
              <button key={item.id} className="cartao-item" onClick={() => abrir(item.id)}>
                <span className={`icone-tipo tipo-${item.tipo.toLowerCase()}`}><Icone nome={TIPOS_ITEM[item.tipo].icone} tamanho={20} /></span>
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

      <button className="botao-flutuante" onClick={() => setEditando(null)} aria-label="Novo item"><Icone nome="mais" tamanho={26} /></button>
      <nav className="barra-inferior">
        <button className="ativa"><Icone nome="grade" /> Cofre</button>
        <button onClick={() => setGerador(true)}><Icone nome="raio" /> Gerador</button>
        <span />
        <button onClick={bloquear}><Icone nome="cadeado" /> Bloquear</button>
        <button onClick={() => setPerfil(true)}><Icone nome="usuario" /> Perfil</button>
      </nav>

      {aberto && editando === undefined && (
        <ItemDetalhe item={aberto} categorias={categorias} avisar={avisar}
                     aoFechar={() => setAberto(null)} aoEditar={() => setEditando(aberto)} aoExcluir={excluirItem} />
      )}
      {editando !== undefined && (
        <ItemFormulario item={editando} categorias={categorias} avisar={avisar} tratarErro={tratarErro}
                        aoFechar={() => setEditando(undefined)} aoSalvar={aoSalvar} />
      )}
      {gerador && <Gerador avisar={avisar} tratarErro={tratarErro} aoFechar={() => setGerador(false)} />}
      {perfil && (
        <Perfil usuario={usuario} avisar={avisar} aoFechar={() => setPerfil(false)}
                aoAtualizar={setUsuario} aoExcluirConta={aoExcluirConta} />
      )}
    </div>
  );
}
