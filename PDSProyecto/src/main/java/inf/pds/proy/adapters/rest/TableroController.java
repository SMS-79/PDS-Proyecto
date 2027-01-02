package inf.pds.proy.adapters.rest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import inf.pds.proy.adapters.rest.dto.ListaTareasDTO;
import inf.pds.proy.adapters.rest.dto.TableroDTO;
import inf.pds.proy.adapters.rest.dto.TarjetaDTO;
import inf.pds.proy.adapters.rest.dto.TipoTarjeta;
import inf.pds.proy.adapters.rest.dto.AccesoTableroCompartidoDTO.RespuestaAcceso;
import inf.pds.proy.adapters.rest.dto.AccesoTableroCompartidoDTO.SolicitudAcceso;
import inf.pds.proy.domain.model.ListaTareas;
import inf.pds.proy.domain.model.Tablero;
import inf.pds.proy.domain.model.Tarjeta;
import inf.pds.proy.domain.model.exceptions.ListaNoExistenteException;
import inf.pds.proy.domain.model.exceptions.TableroNoExistenteException;
import inf.pds.proy.domain.model.exceptions.UsuarioNoExistenteException;
import inf.pds.proy.domain.model.ids.ListaTareasId;
import inf.pds.proy.domain.model.ids.TableroId;
import inf.pds.proy.domain.model.ids.UsuarioId;
import inf.pds.proy.domain.model.ids.TableroId.IdentificadorTableroException;
import inf.pds.proy.domain.model.ids.TarjetaId;
import inf.pds.proy.domain.ports.input.TableroService;
import inf.pds.proy.adapters.mappers.TableroMapper;
import inf.pds.proy.adapters.rest.dto.TableroRespuestaDTO;

@RestController
@RequestMapping("/api/tableros")
public class TableroController {

	private final TableroService tableroService;
	private final TableroMapper tableroMapper;
	
	public TableroController(TableroService tableroService, TableroMapper tableroMapper) {
		this.tableroService = tableroService;
		this.tableroMapper = tableroMapper;
	}

	@PostMapping("/compartidos/acceso")
	public ResponseEntity<RespuestaAcceso> accederTableroCompartido(@RequestBody SolicitudAcceso datos) {
		if(datos.url() == null || datos.url().isBlank() || datos.email() == null || datos.email().isBlank()) {
			return ResponseEntity.badRequest().build();
		}

		try {
			TableroService.ResultadoAcceso resultado = tableroService.accederTableroCompartido(datos.url(), datos.email());

			return ResponseEntity.ok(new RespuestaAcceso(
				resultado.tablero().getId().getId(),
				resultado.yaEraMiembro()));
		} catch (TableroNoExistenteException | UsuarioNoExistenteException e) {
			return ResponseEntity.notFound().build();
		}
	}
	
	
	@PostMapping
	public ResponseEntity<Tablero> crear(@RequestBody TableroDTO tablero){
		if(tablero.getNombre() == null || tablero.getNombre().isBlank() || tablero.getPropietario() == null || tablero.getPropietario().getEmail() == null || tablero.getPropietario().getEmail().isBlank()){
			return ResponseEntity.badRequest().build();
		}
		try {
			Tablero table = tableroService.crearTablero(tablero.getNombre().strip(), tablero.getPropietario().getEmail().strip());
			return ResponseEntity.ok(table);
		} catch (IdentificadorTableroException e) {
			e.printStackTrace();
		} catch (UsuarioNoExistenteException e){
			return ResponseEntity.notFound().build();
		}
		
		return ResponseEntity.badRequest().build();
		
	}
	
	@GetMapping
	public ResponseEntity<List<Tablero>> obtenerTableros(){
		return ResponseEntity.ok(tableroService.obtenerTableros());
	}

	@GetMapping("/email")
	public ResponseEntity<List<Tablero>> obtenerTablerosByEmail(@RequestParam String email){
		if(email.isBlank()){
			return ResponseEntity.badRequest().build();
		}
		return ResponseEntity.ok(tableroService.obtenerTablerosByEmail(email));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TableroRespuestaDTO> obtener(@PathVariable Long id){
		try {
			return tableroService.filtrarTableroById(TableroId.of(id))
					.map(tableroMapper::toRespuestaDTO)
					.map(ResponseEntity::ok)
					.orElse(ResponseEntity.notFound().build());
		} catch (IdentificadorTableroException e) {
			e.printStackTrace();
		}

		return ResponseEntity.badRequest().build();
	}
	
	@PatchMapping("/{id}/bloquear")
	public ResponseEntity<Tablero> bloquear(@PathVariable Long id, @RequestBody LocalDateTime fechaBloqueo){
		try {
			tableroService.bloquearTablero(TableroId.of(id), fechaBloqueo);
			return ResponseEntity.noContent().build();
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch (IdentificadorTableroException e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
	@PatchMapping("/{id}/desbloquear")
	public ResponseEntity<Tablero> desbloquear(@PathVariable Long id){
		try {
			tableroService.desbloquearTablero(TableroId.of(id));
			return ResponseEntity.noContent().build();
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch (IdentificadorTableroException e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Tablero> eliminarTablero(@PathVariable Long id){
		try {
			tableroService.eliminarTablero(TableroId.of(id));
			return ResponseEntity.noContent().build();
		} catch (IdentificadorTableroException e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
	@PostMapping("/{id}/listas")
	public ResponseEntity<ListaTareas> crearLista(@PathVariable Long id, @RequestBody ListaTareasDTO listaTarea){
		try{
			ListaTareas lista = tableroService.crearLista(TableroId.of(id), listaTarea.getTipo());
			return ResponseEntity.ok(lista);
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch (IdentificadorTableroException e) {
			e.printStackTrace();
		} 
		
		return ResponseEntity.badRequest().build();
	}
	
	
	@GetMapping("/{id}/listas")
	public ResponseEntity<List<ListaTareas>> obtenerListasTablero(@PathVariable String id){
		try {
			return ResponseEntity.ok(tableroService.obtenerListas(id));
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} 
		
		return ResponseEntity.badRequest().build();
	}
	
	@GetMapping("/{id}/listas/{listaId}")
	public ResponseEntity<ListaTareas> obtenerListaTablero(@PathVariable String id, @PathVariable Long listaId){
		try {
			Optional<ListaTareas> lista = tableroService.filtrarListaById(id, ListaTareasId.of(listaId));
			if(lista.isPresent()) {
				return ResponseEntity.ok(lista.get());
			}		
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch(Exception e) {
			e.printStackTrace();
		} 
		
		return ResponseEntity.badRequest().build();
	}
	
	@GetMapping("/{id}/listas/{listaId}/setLimite/{limite}")
	public ResponseEntity<ListaTareas> setLimiteListaTablero(@PathVariable Long id, @PathVariable Long listaId, @PathVariable int limite){
		try {
			tableroService.setLimiteLista(TableroId.of(id), ListaTareasId.of(listaId), limite);
			return ResponseEntity.noContent().build();
		} catch (TableroNoExistenteException | ListaNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch(Exception e) {
			e.printStackTrace();
		} 
		
		return ResponseEntity.badRequest().build();
	}
	
	@GetMapping("/{id}/listas/{listaId}/addCamino/{listaCamino}")
	public ResponseEntity<ListaTareas> setCaminoListaTablero(@PathVariable Long id, @PathVariable Long listaId, @PathVariable Long listaCamino){
		try {
			tableroService.addCaminoLista(TableroId.of(id), ListaTareasId.of(listaId), ListaTareasId.of(listaId));
			return ResponseEntity.noContent().build();
		} catch (TableroNoExistenteException | ListaNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch(Exception e) {
			e.printStackTrace();
		} 
		
		return ResponseEntity.badRequest().build();
	}

	@DeleteMapping("/{id}/listas/{listaId}")
	public ResponseEntity<ListaTareas> eliminarListaTablero(@PathVariable Long id, @PathVariable Long listaId){
		try {
			tableroService.eliminarLista(TableroId.of(id), ListaTareasId.of(listaId));
			return ResponseEntity.noContent().build();
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch(Exception e) {
			e.printStackTrace();
		} 
		
		return ResponseEntity.badRequest().build();
	}
	
	@PostMapping("/{id}/listas/{listaId}/tarjeta")
	public ResponseEntity<Tarjeta> crearTarjeta(@PathVariable Long id, @PathVariable Long listaId, @RequestBody TarjetaDTO tarjeta){
		try {
			Tarjeta card;
			if(tarjeta.getTipoTarjeta().equals(TipoTarjeta.Tarea)) {
				card = tableroService.crearTarjetaTarea(TableroId.of(id), ListaTareasId.of(listaId), tarjeta.getNombre(), tarjeta.getEtiquetaNombre(), tarjeta.getEtiquetaColor(), tarjeta.getFechaLimite(), UsuarioId.of(tarjeta.getResponsable()), tarjeta.getDescripcion());
			}
			else {
				card = tableroService.crearTarjetaCheckList(TableroId.of(id), ListaTareasId.of(listaId), tarjeta.getNombre(), tarjeta.getEtiquetaNombre(), tarjeta.getEtiquetaColor(), tarjeta.getFechaLimite(), UsuarioId.of(tarjeta.getResponsable()));
			}
				
			return ResponseEntity.ok(card);
				
		} catch (UsuarioNoExistenteException | TableroNoExistenteException | ListaNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch(Exception e) {
			e.printStackTrace();
		} 
		
		return ResponseEntity.badRequest().build();
	}
	
	@GetMapping("/{id}/listas/{listaId}/tarjetas")
	public ResponseEntity<List<Tarjeta>> obtenerTarjetasLista(@PathVariable String id, @PathVariable Long listaId){
		try {
			return ResponseEntity.ok(tableroService.obtenerTarjetas(id, ListaTareasId.of(listaId)));
		} catch (TableroNoExistenteException | ListaNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
	@GetMapping("/{id}/listas/{listaId}/tarjetas/{tarjetaId}")
	public ResponseEntity<Tarjeta> obtenerTarjetaLista(@PathVariable String id, @PathVariable Long listaId, @PathVariable Long tarjetaId){
		try {
			Optional<Tarjeta> tarjeta = tableroService.filtrarTarjetasById(id, ListaTareasId.of(listaId), TarjetaId.of(tarjetaId));
			if(tarjeta.isPresent()) {
				return ResponseEntity.ok(tarjeta.get());
			}
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
	@GetMapping("/{id}/tarjetas/{etiqueta}")
	public ResponseEntity<List<Tarjeta>> obtenerTarjetaListaPorEtiqueta(@PathVariable String id, @PathVariable String etiqueta){
		try {
			return ResponseEntity.ok(tableroService.obtenerTarjetasEtiqueta(id, etiqueta));
		} catch (TableroNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
	@PatchMapping("/{id}/listas/{listaId}/tarjeta/{tarjetaId}/cambiar")
	public ResponseEntity<Tarjeta> cambiarTarjeta(@PathVariable Long id, @PathVariable Long listaId, @PathVariable TarjetaId tarjetaId, @RequestBody Long listaObjId){
		try {
			tableroService.moverTarjeta(TableroId.of(id), ListaTareasId.of(listaId), tarjetaId, ListaTareasId.of(listaObjId));
			return ResponseEntity.noContent().build();
		} catch (TableroNoExistenteException | ListaNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return ResponseEntity.badRequest().build();
	}
	
	@PatchMapping("/{id}/listas/{listaId}/tarjeta/{tarjetaId}/completar")
	public ResponseEntity<Tarjeta> alternarCompletarTarjeta(@PathVariable Long id, @PathVariable Long listaId, @PathVariable TarjetaId tarjetaId, @RequestBody Long listaObjId){
		try {
			
			tableroService.alternarCompletarTarjeta(TableroId.of(id), ListaTareasId.of(listaId), tarjetaId);
			return ResponseEntity.noContent().build();
					
		} catch (TableroNoExistenteException | ListaNoExistenteException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return ResponseEntity.badRequest().build();
	}
	
	
	
	@DeleteMapping("/{id}/listas/{listaId}/tarjetas/{tarjetaId}")
	public ResponseEntity<Tarjeta> eliminarTarjetaLista(@PathVariable Long id, @PathVariable Long listaId, @PathVariable Long tarjetaId){
		try {
			tableroService.eliminarTarjeta(TableroId.of(id), ListaTareasId.of(listaId) , TarjetaId.of(tarjetaId));
			return ResponseEntity.noContent().build();
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		return ResponseEntity.badRequest().build();
	}
	
}
