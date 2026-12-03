import subprocess
def cls(name, attrs=(), meths=(), stereo=None, abstract=False, fill="#FFFFFF"):
    nm = f"<I>{name}</I>" if abstract else name
    st = f"&laquo;{stereo}&raquo;<BR/>" if stereo else ""
    a = "".join(f'<TR><TD ALIGN="LEFT" BORDER="0">{x}</TD></TR>' for x in attrs) or '<TR><TD BORDER="0"> </TD></TR>'
    m = "".join(f'<TR><TD ALIGN="LEFT" BORDER="0">{x}</TD></TR>' for x in meths)
    t = f'<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="3" BGCOLOR="{fill}"><TR><TD><B>{st}{nm}</B></TD></TR><HR/>{a}'
    if meths: t += f'<HR/>{m}'
    return f'  {name} [label=<{t}</TABLE>>];\n'
def render(fn, body, rankdir="TB", extra=""):
    dot = f'digraph G {{ rankdir={rankdir}; node [shape=plain fontname="Helvetica" fontsize=10]; edge [fontname="Helvetica" fontsize=9]; nodesep=0.5; ranksep=0.6; {extra}\n{body}}}'
    open(f"img/{fn}.dot","w").write(dot)
    subprocess.run(["dot","-Tpng","-Gdpi=130",f"img/{fn}.dot","-o",f"img/{fn}.png"],check=True)
# edge helpers (UML arrowheads)
def assoc(a,b,l="",ta="",tb="",dir_="forward"):  # a --> b navegable
    return f'  {a} -> {b} [arrowhead=vee label="{l}" taillabel="{ta}" headlabel="{tb}"];\n'
def comp(whole,part,l="",tw="1",tp="*"):  # filled diamond at whole
    return f'  {whole} -> {part} [arrowtail=diamond dir=back arrowhead=none label="{l}" taillabel="{tw}" headlabel="{tp}"];\n'.replace("dir=back arrowhead=none","dir=back arrowhead=none").replace("arrowtail=diamond","arrowtail=diamond")
def aggr(whole,part,l="",tw="1",tp="*"):
    return f'  {whole} -> {part} [arrowtail=odiamond dir=back label="{l}" taillabel="{tw}" headlabel="{tp}"];\n'
def inh(child,parent): return f'  {child} -> {parent} [arrowhead=empty];\n'
def real(child,iface): return f'  {child} -> {iface} [arrowhead=empty style=dashed];\n'
def dep(a,b,l=""): return f'  {a} -> {b} [arrowhead=vee style=dashed label="{l}"];\n'

# ---------- Diagrama de clases de dominio ----------
D=[("Rol",["- id: Long","- nombre: String","- descripcion: String"]),
("Usuario",["- id: Long","- nombres: String","- apellidos: String","- correo: String","- contrasena: String","- telefono: String"]),
("Deporte",["- id: Long","- nombre: String","- descripcion: String"]),
("ComplejoDeportivo",["- id: Long","- nombre: String","- direccion: String","- telefono: String","- descripcion: String"]),
("Cancha",["- id: Long","- nombre: String","- capacidad: Integer","- precioPorHora: BigDecimal","- estado: EstadoCancha"]),
("HorarioAtencion",["- id: Long","- diaSemana: DayOfWeek","- horaApertura: LocalTime","- horaCierre: LocalTime","- activo: Boolean"]),
("Disponibilidad",["- id: Long","- fecha: LocalDate","- horaInicio: LocalTime","- horaFin: LocalTime","- estado: EstadoDisponibilidad"]),
("Reserva",["- id: Long","- codigo: String","- fechaCreacion: LocalDateTime","- total: BigDecimal","- estado: EstadoReserva"]),
("DetalleReserva",["- id: Long","- precioUnitario: BigDecimal","- subtotal: BigDecimal"]),
("Pago",["- id: Long","- monto: BigDecimal","- fechaPago: LocalDateTime","- estado: EstadoPago","- referencia: String"]),
("MetodoPago",["- id: Long","- nombre: String","- descripcion: String","- activo: Boolean"]),
("Promocion",["- id: Long","- codigo: String","- descripcion: String","- porcentajeDescuento: BigDecimal","- fechaInicio: LocalDate","- fechaFin: LocalDate"]),
("Notificacion",["- id: Long","- tipo: TipoNotificacion","- mensaje: String","- fecha: LocalDateTime","- leida: Boolean"]),
("Calificacion",["- id: Long","- puntuacion: Integer","- fecha: LocalDate"]),
("Resena",["- id: Long","- comentario: String","- fecha: LocalDate"])]
b="".join(cls(n,a,fill="#EAF2FB") for n,a in D)
E=[("EstadoCancha",["ACTIVA","MANTENIMIENTO","INACTIVA"]),("EstadoDisponibilidad",["DISPONIBLE","RESERVADA"]),
("EstadoReserva",["PENDIENTE","CONFIRMADA","CANCELADA"]),("EstadoPago",["PENDIENTE","COMPLETADO","REEMBOLSADO"]),("TipoNotificacion",["RESERVA_CREADA","RESERVA_CONFIRMADA","RESERVA_CANCELADA"])]
b+="".join(cls(n,vals,stereo="enumeration",fill="#FFF6DD") for n,vals in E)
b+=assoc("Usuario","Rol","tiene","*","1")
b+=comp("ComplejoDeportivo","Cancha","contiene","1","1..*")
b+=assoc("Cancha","Deporte","practica","*","1")
b+=comp("Cancha","HorarioAtencion","funciona en","1","*")
b+=comp("Cancha","Disponibilidad","ofrece","1","*")
b+=assoc("Usuario","Reserva","realiza","1","*")
b+=comp("Reserva","DetalleReserva","contiene","1","1..*")
b+=assoc("DetalleReserva","Disponibilidad","ocupa","*","1")
b+=assoc("Reserva","Pago","se paga con","1","0..1")
b+=assoc("Pago","MetodoPago","usa","*","1")
b+=assoc("Reserva","Promocion","aplica","*","0..1")
b+=assoc("Usuario","Notificacion","recibe","1","*")
b+=assoc("Usuario","Calificacion","emite","1","*")
b+=assoc("Calificacion","Cancha","recibe","*","1")
b+=assoc("Usuario","Resena","escribe","1","*")
b+=assoc("Resena","Cancha","recibe","*","1")
for cl,en in [("Cancha","EstadoCancha"),("Disponibilidad","EstadoDisponibilidad"),("Reserva","EstadoReserva"),("Pago","EstadoPago"),("Notificacion","TipoNotificacion")]:
    b+=dep(cl,en)
render("clases_dominio",b,rankdir="LR",extra="splines=true; nodesep=0.35; ranksep=0.9;")

# ---------- Paquetes ----------
pk=''
for n,l in [("controller","controller"),("dto","dto"),("service","service"),("impl","service.impl"),("repository","repository"),("model","model"),("enums","model.enums"),("exception","exception"),("config","config"),
            ("singleton","pattern.singleton"),("strategy","pattern.strategy"),("builder","pattern.builder"),("decorator","pattern.decorator"),("factory","pattern.factory"),("observer","pattern.observer")]:
    pk+=f'  {n} [shape=tab label="{l}" style=filled fillcolor="{"#EAF2FB" if not l.startswith("pattern") else "#E8F5E9"}" fontname="Helvetica" fontsize=11];\n'
for a,bb in [("controller","service"),("controller","dto"),("controller","model"),("repository","model"),("model","enums"),("impl","repository"),("impl","dto"),("impl","exception"),("impl","builder"),("impl","observer"),("impl","singleton"),("impl","factory"),("impl","strategy"),("builder","strategy"),("builder","decorator"),("decorator","singleton"),("strategy","singleton"),("observer","service"),("factory","model"),("config","repository"),("config","service")]:
    pk+=f'  {a} -> {bb} [arrowhead=vee style=dashed];\n'
pk+='  impl -> service [arrowhead=empty style=dashed label="implementa"];\n'
dot='digraph G{rankdir=TB; nodesep=0.5; ranksep=0.8; edge[fontname="Helvetica" fontsize=9];\n'+pk+'}'
open("img/paquetes.dot","w").write(dot); subprocess.run(["dot","-Tpng","-Gdpi=130","img/paquetes.dot","-o","img/paquetes.png"],check=True)

# ---------- Patrones ----------
# Singleton
s=cls("ConfiguracionSistema",["- instancia: ConfiguracionSistema {static}","- horasMinimasCancelacion: int","- maxBloquesPorReserva: int","- porcentajeCargoServicio: BigDecimal","- inicioHoraPunta / finHoraPunta: LocalTime"],["- ConfiguracionSistema()","+ getInstance(): ConfiguracionSistema {static}"],stereo="Singleton",fill="#E8F5E9")
for c in ["ReservaServiceImpl","CargoServicioDecorator","TarifaHoraPunta"]: s+=cls(c)+dep(c,"ConfiguracionSistema","usa")
render("p_singleton",s)
# Factory
f=cls("PagoCreator",[],["# crearProcesador(): ProcesadorPago {abstract}","+ registrarPago(reserva, metodo): Pago"],abstract=True,fill="#E8F5E9")
f+=cls("ProcesadorPago",[],["+ procesar(monto): String"],stereo="interface",fill="#E8F5E9")
for n in ["Efectivo","Transferencia","Tarjeta"]:
    f+=cls(f"Pago{n}Creator",[],["# crearProcesador(): ProcesadorPago"])+cls(f"Procesador{n}")
    f+=inh(f"Pago{n}Creator","PagoCreator")+real(f"Procesador{n}","ProcesadorPago")+dep(f"Pago{n}Creator",f"Procesador{n}","crea")
f+=cls("PagoCreatorRegistry",[],["+ obtener(nombreMetodo): PagoCreator"])+aggr("PagoCreatorRegistry","PagoCreator","","1","*")
f+=cls("PagoServiceImpl")+dep("PagoServiceImpl","PagoCreatorRegistry")
render("p_factory",f)
# Builder
bl=cls("ReservaBuilder",["- usuario: Usuario","- promocion: Promocion","- bloques: List&lt;Disponibilidad&gt;"],["+ conUsuario(u): ReservaBuilder","+ agregarBloque(d): ReservaBuilder","+ conPromocion(p): ReservaBuilder","+ build(): Reserva"],stereo="Builder",fill="#E8F5E9")
bl+=cls("Reserva",fill="#EAF2FB")+dep("ReservaBuilder","Reserva","construye")+cls("SelectorTarifa")+dep("ReservaBuilder","SelectorTarifa")+cls("ReservaServiceImpl")+dep("ReservaServiceImpl","ReservaBuilder","usa")
render("p_builder",bl,rankdir="LR")
# Decorator
dc=cls("CalculadorTotal",[],["+ calcular(): BigDecimal","+ descripcion(): String"],stereo="interface",fill="#FFF6DD")
dc+=cls("TotalBase",["- detalles: List&lt;DetalleReserva&gt;"],["+ calcular(): BigDecimal"])
dc+=cls("CalculadorDecorator",["# envuelto: CalculadorTotal"],[],abstract=True)
dc+=cls("DescuentoPromocionDecorator",["- promocion: Promocion"],["+ calcular(): BigDecimal"])+cls("CargoServicioDecorator",[],["+ calcular(): BigDecimal"])
dc+=real("TotalBase","CalculadorTotal")+real("CalculadorDecorator","CalculadorTotal")+inh("DescuentoPromocionDecorator","CalculadorDecorator")+inh("CargoServicioDecorator","CalculadorDecorator")
dc+=aggr("CalculadorDecorator","CalculadorTotal","envuelve","1","1")
render("p_decorator",dc)
# Strategy
st=cls("EstrategiaTarifa",[],["+ aplica(bloque): boolean","+ precioPorHora(cancha, bloque): BigDecimal","+ nombre(): String"],stereo="interface",fill="#E8F5E9")
st+=cls("TarifaNormal")+cls("TarifaHoraPunta",[],["factor 1.25"])+cls("TarifaFinDeSemana",[],["factor 1.15"])
for n in ["TarifaNormal","TarifaHoraPunta","TarifaFinDeSemana"]: st+=real(n,"EstrategiaTarifa")
st+=cls("SelectorTarifa",[],["+ seleccionar(bloque): EstrategiaTarifa"],stereo="Context")+aggr("SelectorTarifa","EstrategiaTarifa","","1","3")
render("p_strategy",st)
# Observer
ob=cls("ReservaSubject",[],["+ registrar(o)","+ quitar(o)","+ notificar(reserva, evento)"],stereo="interface",fill="#E8F5E9")
ob+=cls("ReservaObserver",[],["+ actualizar(reserva, evento)"],stereo="interface",fill="#E8F5E9")
ob+=cls("ReservaPublisher",["- observadores: List&lt;ReservaObserver&gt;"])+cls("NotificacionObserver")+cls("DisponibilidadObserver")
ob+=cls("EventoReserva",["CREADA","CONFIRMADA","CANCELADA"],stereo="enumeration",fill="#FFF6DD")
ob+=real("ReservaPublisher","ReservaSubject")+real("NotificacionObserver","ReservaObserver")+real("DisponibilidadObserver","ReservaObserver")+aggr("ReservaPublisher","ReservaObserver","notifica","1","*")+dep("ReservaObserver","EventoReserva")
ob+=cls("ReservaServiceImpl")+dep("ReservaServiceImpl","ReservaSubject")
render("p_observer",ob)
# Arquitectura capas
ar='''  node [shape=box style="rounded,filled" fontname="Helvetica" fontsize=11 width=3.4];
  C [label="controller\\n(REST, @RestController)" fillcolor="#FDEBD0"];
  S [label="service  (interfaces)" fillcolor="#D6EAF8"];
  I [label="service.impl  (@Service, reglas de negocio)" fillcolor="#D6EAF8"];
  R [label="repository  (Spring Data JPA)" fillcolor="#D5F5E3"];
  M [label="model  (15 entidades de dominio)" fillcolor="#EAF2FB"];
  P [label="pattern.*  (Singleton, Builder, Factory,\\nDecorator, Strategy, Observer)" fillcolor="#E8F5E9"];
  C->S; S->I [style=dashed arrowhead=empty label=" implementa"]; I->R; R->M; I->P;
'''
open("img/capas.dot","w").write('digraph G{rankdir=TB; nodesep=0.6; ranksep=0.5;\n'+ar+'}'); subprocess.run(["dot","-Tpng","-Gdpi=130","img/capas.dot","-o","img/capas.png"],check=True)
print("ok")
