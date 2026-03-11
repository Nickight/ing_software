package com.proyecto.ing.software.controller;



import com.proyecto.ing.software.dto.UsuarioRequest;
import com.proyecto.ing.software.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/usuarios-web")
public class UsuarioWebController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        return "usuario-list";
    }

    @GetMapping("/nuevo")
    public String nuevoUsuario(Model model) {
        model.addAttribute("usuario", new UsuarioRequest());
        return "usuario-form";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(UsuarioRequest request) {
        usuarioService.crearUsuario(request);
        return "redirect:/usuarios-web";
    }

    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model) {
        var usuario = usuarioService.obtenerUsuario(id);

        UsuarioRequest request = new UsuarioRequest();
        request.setNombre(usuario.getNombre());
        request.setEmail(usuario.getEmail());
        request.setEdad(usuario.getEdad());

        model.addAttribute("usuarioId", usuario.getId());
        model.addAttribute("usuario", request);

        return "usuario-form";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarUsuario(@PathVariable Long id, UsuarioRequest request) {
        usuarioService.actualizarUsuario(id, request);
        return "redirect:/usuarios-web";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return "redirect:/usuarios-web";
    }
}
