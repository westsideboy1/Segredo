import Icone from './Icone.jsx';

export default function Marca({ grande = false }) {
  return (
    <div className={`marca ${grande ? 'grande' : ''}`}>
      <span className="marca-icone"><Icone nome="escudo" tamanho={grande ? 30 : 20} /></span>
      Segredo
    </div>
  );
}
