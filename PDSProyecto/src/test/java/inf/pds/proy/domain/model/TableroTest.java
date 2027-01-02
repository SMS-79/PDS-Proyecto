package inf.pds.proy.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import inf.pds.proy.domain.model.ids.TableroId;
import inf.pds.proy.domain.model.ids.TableroId.IdentificadorTableroException;
import inf.pds.proy.domain.model.ids.UsuarioId;

class TableroTest {

    private Tablero tablero;
    private Usuario propietario;

    @BeforeEach
    void setUp() throws IdentificadorTableroException {
    	propietario = new Usuario(new UsuarioId(12345L), "Pedro", "pedro@test.com", "1234");
        tablero = new Tablero(TableroId.random(), "Tablero Proyecto", propietario, "url-proyecto");
    }


    @Test
    void addMiembro_noDuplicaAlUsuarioSiYaParticipa() { 
        Usuario participante1 = new Usuario(
            new UsuarioId(6666L),
            "Pedro",
            "pedro@testeos.es",
            "1234"
        );

        Usuario participante2 = new Usuario(
            new UsuarioId(7777L),
            "Salva",
            "salva@testeos.es",
            "hola"
        );

        tablero.addMiembro(participante1);
        tablero.addMiembro(participante2);
        tablero.addMiembro(participante1);

        int apariciones = tablero.getMiembros().stream()
                            .filter(miembro -> miembro.getEmail().equals(participante1.getEmail()))
                            .toList()
                            .size();

        assertEquals(1, apariciones);
        assertTrue(tablero.esMiembro(participante2.getEmail()));
        assertEquals(propietario, tablero.getPropietario());
    }
    
    @Test
    void crearTableros_conMismoNombre_generaURLDistintas() {
        Tablero tablero1 = new Tablero(
            TableroId.random(), "Proyecto PDS", propietario
        );

        Tablero tablero2 = new Tablero(
            TableroId.random(), "Proyecto PDS", propietario
        );

        assertFalse(tablero1.getUrl().equals(tablero2.getUrl()));
    }

    @Test
    void crearLista_añadeListaAlTablero() {
        ListaTareas lista = tablero.crearLista("TODO");

        assertNotNull(lista);
        assertEquals("TODO", lista.getTipo());
        assertEquals(1, tablero.getListas().size());
    }

    @Test
    void eliminarLista_eliminaLaListaDelTablero() {
        ListaTareas lista = tablero.crearLista("DONE");
        assertEquals(1, tablero.getListas().size());

        tablero.eliminarLista(lista.getId());

        assertTrue(tablero.getListas().isEmpty());
    }

    @Test
    void obtenerLista_encuentraLaListaPorId() {
        ListaTareas lista = tablero.crearLista("DOING");

        Optional<ListaTareas> listaEncontrada = tablero.obtenerLista(lista.getId());

        assertTrue(listaEncontrada.isPresent());
        assertEquals("DOING", listaEncontrada.get().getTipo());
    }

    // Tests de Tarjetas (Tareas) 

    @Test
    void crearTarjetaTarea_laAñadeALaListaCorrecta() throws Exception {
        ListaTareas lista = tablero.crearLista("TODO");
        Usuario responsable = new Usuario(UsuarioId.random(), "Ana", "ana@test.com", "abcd");
        LocalDate limite = LocalDate.now().plusDays(5);

        TarjetaTarea tarjeta = tablero.crearTarjetaTarea(
                lista.getId(), "Subir a prod", null, limite, responsable, "Descripción prod");

        assertNotNull(tarjeta);
        assertEquals("Subir a prod", tarjeta.getNombre());
        
        // Verificamos que se añadió a la lista
        ListaTareas listaActualizada = tablero.obtenerLista(lista.getId()).get();
        assertEquals(1, listaActualizada.getTarjetas().size());
        assertTrue(listaActualizada.getTarjetas().contains(tarjeta));
    }

    @Test
    void eliminarTarjetaDeLista_laQuitaDeLaLista() throws Exception {
        ListaTareas lista = tablero.crearLista("BACKLOG");
        TarjetaTarea tarjeta = tablero.crearTarjetaTarea(
                lista.getId(), "Tarea a borrar", null, LocalDate.now(), propietario, "Descripción prod");

        // Llamamos al método correcto con la firma exacta que tienes en Tablero.java
        tablero.eliminarTarjetaDeLista(lista.getId(), tarjeta.getId());

        ListaTareas listaActualizada = tablero.obtenerLista(lista.getId()).get();
        assertTrue(listaActualizada.tarjetasEmpty());
    }

    //  Tests de Tarjetas (CheckList) 

    @Test
    void crearTarjetaCheckList_laAñadeALaListaCorrecta() throws Exception {
        ListaTareas lista = tablero.crearLista("QA");

        TarjetaCheckList tarjetaCL = tablero.crearTarjetaCheckList(
                lista.getId(), "Checklist de pruebas", null, LocalDate.now(), propietario);

        assertNotNull(tarjetaCL);
        
        ListaTareas listaActualizada = tablero.obtenerLista(lista.getId()).get();
        assertEquals(1, listaActualizada.getTarjetas().size());
        assertTrue(listaActualizada.getTarjetas().contains(tarjetaCL));
    }

    @Test
    void interactuarConCheckList_aTravesDelTablero() throws Exception {
        ListaTareas lista = tablero.crearLista("DOING");
        TarjetaCheckList tarjetaCL = tablero.crearTarjetaCheckList(
                lista.getId(), "Pasos", null, LocalDate.now(), propietario);

        // Modificamos el estado interno de la checklist (ya que la tenemos instanciada)
        CheckListItem item1 = new CheckListItem("Paso 1");
        tarjetaCL.addItem(item1);

        ListaTareas listaActualizada = tablero.obtenerLista(lista.getId()).get();
        TarjetaCheckList tarjetaGuardada = (TarjetaCheckList) listaActualizada.getTarjetas().get(0);
        
        assertEquals(1, tarjetaGuardada.getItems().size());
        assertFalse(tarjetaGuardada.todosCompletados());

        item1.setCompletado(true);
        assertTrue(tarjetaGuardada.todosCompletados());
    }

    // Tests de Reglas de Negocio del Agregado 

    @Test
    void operarEnTableroBloqueado_lanzaExcepcion() {
        ListaTareas lista = tablero.crearLista("TODO");
        
        // Bloqueamos el tablero
        tablero.setBloqueado(true);

        assertThrows(IllegalStateException.class, () -> 
            tablero.crearTarjetaTarea(lista.getId(), "No se debe crear", null, LocalDate.now(), propietario, "Descripción")
        );
        
        assertThrows(IllegalStateException.class, () -> 
            tablero.crearTarjetaCheckList(lista.getId(), "Ni esta tampoco", null, LocalDate.now(), propietario)
        );
    }
}