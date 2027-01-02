package inf.pds.proy.adapters.mappers;
import org.springframework.stereotype.Component;

import inf.pds.proy.adapters.jpa.entity.TableroEntity;
import inf.pds.proy.domain.model.Tablero;
import inf.pds.proy.domain.model.Usuario;
import inf.pds.proy.domain.model.ids.TableroId;
import inf.pds.proy.domain.model.ids.TableroId.IdentificadorTableroException;
import inf.pds.proy.adapters.rest.dto.TableroRespuestaDTO;

@Component
public class TableroMapper {
	
	private UsuarioMapper userMapper; 
	private ListaTareasMapper listaMapper;
	private HistorialOpsMapper historialMapper;
	
	public TableroMapper(UsuarioMapper userMapper, ListaTareasMapper listaMapper, HistorialOpsMapper historialMapper) {
		this.userMapper = userMapper;
		this.listaMapper = listaMapper;
		this.historialMapper = historialMapper;
	}

	public TableroRespuestaDTO toRespuestaDTO(Tablero tablero) {
		return new TableroRespuestaDTO(
			tablero.getId(),
			tablero.getNombre(),
			tablero.getUrl(),
			userMapper.toRespuestaDTO(tablero.getPropietario()),
			tablero.getListas().stream()
				.map(listaMapper::toRespuestaDTO)
				.toList()
		);
	}
	
	public TableroEntity toEntity(Tablero table) {
		TableroEntity tableroEntity = new TableroEntity();
		tableroEntity.setBloqueado(table.isBloqueado());
		tableroEntity.setBloqueoFin(table.getBloqueoFin());
		tableroEntity.setListaCompletadas(listaMapper.toEntity(table.getListaCompletadas()));	
		tableroEntity.setHistorialOp(table.getHistorialOp().stream()
				.map(historialMapper::toEntity)
				.toList());
		tableroEntity.setId(table.getId().getId());
		tableroEntity.setListaTareas(table.getListas().stream()
				.map(listaMapper::toEntity)
				.toList());
		tableroEntity.getListaTareas()
				.forEach(lista -> lista.setTablero(tableroEntity));;
		tableroEntity.setMiembros(table.getMiembros().stream()
				.map(userMapper::toEntity)
				.toList());
		tableroEntity.setNombre(table.getNombre());
		tableroEntity.setPropietario(userMapper.toEntity(table.getPropietario()));
		tableroEntity.setUrl(table.getUrl());
		return tableroEntity;
		
	}
	
	public Tablero toDomain(TableroEntity tableroEntity) {
		Tablero table = new Tablero();
		try {
			table = new Tablero(TableroId.of(tableroEntity.getId()), tableroEntity.getNombre(), userMapper.toDomain(tableroEntity.getPropietario()), tableroEntity.getUrl());
		}catch (IdentificadorTableroException e) {
			e.printStackTrace();
		}
			
		table.setBloqueado(tableroEntity.isBloqueado());
		table.setBloqueoFin(tableroEntity.getBloqueoFin());
		table.setListaCompletadas(listaMapper.toDomain(tableroEntity.getListaCompletadas()));
		table.setListas(tableroEntity.getListaTareas().stream().map(listaMapper::toDomain).toList());
		table.setHistorialOp(tableroEntity.getHistorialOp().stream().map(historialMapper::toDomain).toList());
	
		for(Usuario u : tableroEntity.getMiembros().stream()
				.map(userMapper::toDomain)
				.toList()){
			table.addMiembro(u);
		}
		
		
		
		
		return table;
		
	}

}
