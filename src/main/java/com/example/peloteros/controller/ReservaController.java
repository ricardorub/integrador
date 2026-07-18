package com.example.peloteros.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.peloteros.model.Cancha;
import com.example.peloteros.model.Reserva;
import com.example.peloteros.model.Usuario;
import com.example.peloteros.service.CanchaService;
import com.example.peloteros.service.ReservaService;
import com.example.peloteros.service.UsuarioService;

import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reserva")
public class ReservaController {

  private final CanchaService canchaService;
  private final ReservaService reservaService;
  private final UsuarioService usuarioService;

  @Autowired
  public ReservaController(CanchaService canchaService,
      ReservaService reservaService,
      UsuarioService usuarioService) {
    this.canchaService = canchaService;
    this.reservaService = reservaService;
    this.usuarioService = usuarioService;
  }

  @GetMapping("/reservar")
  public String reservar(@RequestParam(value = "canchaId", required = false) Long canchaId, Model model, Principal principal) {
    if (principal == null) {
      return "redirect:/usuario/login";
    }
    String email = principal.getName();
    Optional<com.example.peloteros.model.Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorEmail(email);

    if (usuarioOptional.isEmpty()) {
      return "redirect:/usuario/login?error=usernotfound";
    }
    com.example.peloteros.model.Usuario usuario = usuarioOptional.get();
    model.addAttribute("usuario", usuario);

    List<Cancha> canchas;
    if (canchaId != null) {
        Cancha cancha = canchaService.obtenerCanchaPorId(canchaId);
        if (cancha != null) {
            canchas = List.of(cancha);
            model.addAttribute("canchaPreseleccionadaId", canchaId);
        } else {
            canchas = canchaService.listarTodas();
        }
    } else {
        canchas = canchaService.listarTodas();
    }
    
    model.addAttribute("canchas", canchas);
    return "reservar";
  }

  @PostMapping("/reservar")
  public String realizarReserva(
      @RequestParam Long canchaId,
      @RequestParam String fecha,
      @RequestParam String horaInicio,
      @RequestParam String horaFin,
      Principal principal,
      RedirectAttributes redirectAttributes,
      Model model) {

    if (principal == null) {
      return "redirect:/usuario/login";
    }
    String username = principal.getName();
    Optional<com.example.peloteros.model.Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorEmail(username);

    if (!usuarioOpt.isPresent()) {
      redirectAttributes.addFlashAttribute("errorMessage", "Error: Usuario autenticado no encontrado.");
      return "redirect:/reserva/reservar";
    }
    com.example.peloteros.model.Usuario usuario = usuarioOpt.get();

    Cancha cancha = canchaService.obtenerCanchaPorId(canchaId);
    if (cancha == null) {
      redirectAttributes.addFlashAttribute("errorMessage", "Cancha no encontrada.");
      return "redirect:/reserva/reservar";
    }

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    LocalDateTime fechaHoraInicio = LocalDateTime.parse(fecha + " " + horaInicio, formatter);
    LocalDateTime fechaHoraFin = LocalDateTime.parse(fecha + " " + horaFin, formatter);

    // Validar que la fecha y hora seleccionada no sea en el pasado
    if (fechaHoraInicio.isBefore(LocalDateTime.now())) {
      redirectAttributes.addFlashAttribute("errorMessage", "Error: No se pueden realizar reservas para fechas u horas pasadas.");
      return "redirect:/reserva/reservar?canchaId=" + canchaId;
    }

    long horas = java.time.Duration.between(fechaHoraInicio, fechaHoraFin).toHours();
    if (horas <= 0) horas = 1; // Fallback for 1-hour slots
    double precioTotal = cancha.getPrecioPorHora() * horas;

    Reserva reserva = new Reserva();
    reserva.setUsuario(usuario);
    reserva.setCancha(cancha);
    reserva.setFechaHoraInicio(fechaHoraInicio);
    reserva.setFechaHoraFin(fechaHoraFin);
    reserva.setPrecioTotal(precioTotal);
    reserva.setEstado("PENDIENTE");

    reservaService.crearReserva(reserva);

    return "redirect:/reserva/confirmacion?reservaId=" + reserva.getId();
  }

  @GetMapping("/misreservas")
  public String misReservas(Model model, Principal principal, RedirectAttributes redirectAttributes) {
    if (principal == null) {
      return "redirect:/usuario/login";
    }
    String email = principal.getName();
    java.util.Optional<com.example.peloteros.model.Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorEmail(email);

    if (!usuarioOpt.isPresent()) {
      redirectAttributes.addFlashAttribute("errorMessage", "Error de sesión: No se pudieron cargar los datos del usuario.");
      return "redirect:/usuario/login?error=session_user_lookup_failed";
    }
    com.example.peloteros.model.Usuario usuario = usuarioOpt.get();

    try {
      List<Reserva> reservasActivas = reservaService.obtenerReservasPorUsuarioYEstado(usuario, "PENDIENTE");
      List<Reserva> reservasConfirmadas = reservaService.obtenerReservasPorUsuarioYEstado(usuario, "CONFIRMADA");
      List<Reserva> reservasCanceladas = reservaService.obtenerReservasPorUsuarioYEstado(usuario, "CANCELADA");

      Comparator<Reserva> porFecha = Comparator.comparing(Reserva::getFechaHoraInicio);
      if (reservasActivas != null) reservasActivas.sort(porFecha);
      if (reservasConfirmadas != null) reservasConfirmadas.sort(porFecha.reversed());
      if (reservasCanceladas != null) reservasCanceladas.sort(porFecha.reversed());

      model.addAttribute("reservasActivas", reservasActivas);
      model.addAttribute("reservasConfirmadas", reservasConfirmadas);
      model.addAttribute("reservasCanceladas", reservasCanceladas);
      model.addAttribute("usuario", usuario);

      return "misreservas";
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("errorMessage", "Error al cargar las reservas: " + e.getMessage());
      return "redirect:/";
    }
  }

  @PostMapping("/cancelar-reserva")
  public String cancelarReserva(
      @RequestParam Long reservaId,
      @RequestParam(required = false) String motivo,
      Principal principal,
      RedirectAttributes redirectAttributes) {

    if (principal == null) {
      redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado.");
      return "redirect:/usuario/login";
    }

    try {
      reservaService.cancelarReserva(reservaId, motivo);
      redirectAttributes.addFlashAttribute("successMessage", "La reserva ha sido cancelada exitosamente.");
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("errorMessage", "No se pudo cancelar la reserva: " + e.getMessage());
    }

    return "redirect:/reserva/misreservas";
  }

  @GetMapping("/detalle/{id}")
  @ResponseBody
  public ResponseEntity<Reserva> getReservaDetalle(@PathVariable Long id, HttpSession session) {
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    try {
      Reserva reserva = reservaService.obtenerReservaPorId(id);
      if (reserva != null && reserva.getUsuario().getId().equals(usuario.getId())) {
        return ResponseEntity.ok(reserva);
      }
      return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
  }

  @GetMapping("/confirmacion")
  public String verConfirmacion(@RequestParam Long reservaId, Model model, Principal principal) {
    if (principal == null) {
      return "redirect:/usuario/login";
    }

    Reserva reserva = reservaService.obtenerReservaPorId(reservaId);
    if (reserva == null) {
      return "redirect:/reserva/misreservas";
    }

    model.addAttribute("reserva", reserva);
    return "confirmacion";
  }

  @GetMapping("/disponibilidad")
  @ResponseBody
  public Map<String, Boolean> obtenerDisponibilidad(
      @RequestParam Long canchaId,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
    return reservaService.obtenerDisponibilidadHorarios(canchaId, fecha);
  }

}
