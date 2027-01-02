package inf.pds.proy.adapters.rest.dto;

import java.util.List;

import inf.pds.proy.domain.model.ids.ListaTareasId;
import inf.pds.proy.domain.model.ids.TableroId;
import inf.pds.proy.domain.model.ids.TarjetaId;

public record TableroRespuestaDTO(
    TableroId id,
    String nombre,
    String url,
    UsuarioRespuestaDTO propietario,
    List<ListaRespuesta> listas
) {
    public record ListaRespuesta(
        ListaTareasId id,
        String tipo,
        List<TarjetaRespuesta> tarjetas
    ) {}

    public record TarjetaRespuesta(
        TarjetaId id,
        String nombre,
        String descripcion
    ) {}
}