package inf.pds.proy.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UsuarioModel {

    @JsonProperty("usuarioId")
    @JsonAlias("id")
    private IdentificadorModel usuarioId;
    private String nombre;
    private String email;

    public UsuarioModel() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) { 
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public IdentificadorModel getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(IdentificadorModel usuarioId) {
        this.usuarioId = usuarioId;
    }

    

}
