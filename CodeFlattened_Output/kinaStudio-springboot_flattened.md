Repository Summary:
Files analyzed: 68
Directories scanned: 345
Total size: 166.87 KB (170878 bytes)
Estimated tokens: 42719
Processing time: 0.48 seconds


## Table of Contents

- [Project Summary](#project-summary)
- [Directory Structure](#directory-structure)
- [Files Content](#files-content)
  - Files By Category:
    - Configuration (4 files):
      - [.gitignore](#_gitignore) - 427 bytes
      - [pom.xml](#pom_xml) - 4.2 KB
      - [resources.yaml](#resources_yaml) - 353 bytes
      - [workspace.globals.yaml](#workspace_globals_yaml) - 27 bytes
    - Documentation (3 files):
      - [API.md](#API_md) - 9.1 KB
      - [CONVENCIONES.md](#CONVENCIONES_md) - 4.3 KB
      - [README.md](#README_md) - 1.8 KB
    - Java (59 files):
      - [AdministradorInicial.java](#AdministradorInicial_java) - 1.4 KB
      - [BloqueoHorario.java](#BloqueoHorario_java) - 2.0 KB
      - [BloqueoHorarioDto.java](#BloqueoHorarioDto_java) - 750 bytes
      - [BloqueoHorarioRepository.java](#BloqueoHorarioRepository_java) - 1.4 KB
      - [Caja.java](#Caja_java) - 305 bytes
      - [Categoria.java](#Categoria_java) - 121 bytes
      - [Cliente.java](#Cliente_java) - 2.3 KB
      - [ClienteDto.java](#ClienteDto_java) - 1.3 KB
      - [ClienteException.java](#ClienteException_java) - 185 bytes
      - [ClienteRepository.java](#ClienteRepository_java) - 520 bytes
      - [and 49 more Java files...]
    - Other (2 files):
      - [.gitattributes](#_gitattributes) - 40 bytes
      - [mvnw](#mvnw) - 11.5 KB
- [Architecture and Relationships](#architecture-and-relationships)
  - [File Dependencies](#file-dependencies)
  - [Class Relationships](#class-relationships)
  - [Component Interactions](#component-interactions)

## Project Summary <a id="project-summary"></a>

# Project Digest: kinaStudio-springboot
Generated on: Sat Dec 26 2026 18:50:30 GMT-0300 (Uruguay Standard Time)
Source: c:\Users\emili\Documents\GitHub\kinaStudio-springboot
Project Directory: c:\Users\emili\Documents\GitHub\kinaStudio-springboot

# Directory Structure
[DIR] .
  [DIR] .git
  [FILE] .gitattributes
  [DIR] .github
    [DIR] workflows
  [FILE] .gitignore
  [DIR] .mvn
    [DIR] wrapper
  [DIR] .postman
    [FILE] resources.yaml
  [DIR] .vscode
  [FILE] API.md
  [DIR] CodeFlattened_Output
  [FILE] CONVENCIONES.md
  [FILE] mvnw
  [FILE] pom.xml
  [DIR] postman
    [DIR] collections
    [DIR] documents
    [DIR] environments
    [DIR] flows
    [DIR] globals
      [FILE] workspace.globals.yaml
    [DIR] mocks
    [DIR] specs
  [FILE] README.md
  [DIR] src
    [DIR] main
      [DIR] java
        [DIR] com
          [DIR] kinastudio
            [DIR] webapp
              [DIR] config
                [FILE] AdministradorInicial.java
                [FILE] ConfiguracionCors.java
                [FILE] SecurityConfig.java
                [FILE] UsuarioDetailsService.java
              [DIR] dominio
                [FILE] BloqueoHorario.java
                [FILE] Caja.java
                [FILE] Categoria.java
                [FILE] Cliente.java
                [FILE] Comision.java
                [FILE] DestinoSenia.java
                [FILE] Estado.java
                [DIR] excepciones
                  [FILE] ClienteException.java
                  [FILE] MaterialException.java
                  [FILE] PagoException.java
                  [FILE] ServicioException.java
                  [FILE] TurnoException.java
                  [FILE] UsuarioException.java
                [FILE] Fachada.java
                [FILE] Material.java
                [FILE] MetodoPago.java
                [FILE] Notificacion.java
                [FILE] Pago.java
                [DIR] repositorios
                  [FILE] BloqueoHorarioRepository.java
                  [FILE] ClienteRepository.java
                  [FILE] MaterialRepository.java
                  [FILE] PagoRepository.java
                  [FILE] ServicioRepository.java
                  [FILE] TurnoRepository.java
                  [FILE] UsuarioRepository.java
                [FILE] Servicio.java
                [FILE] ServicioEmail.java
                [FILE] ServicioEmailSmtp.java
                [FILE] SistemaAcceso.java
                [FILE] SistemaAgenda.java
                [FILE] SistemaPago.java
                [FILE] SistemaStudio.java
                [FILE] Telefonos.java
                [FILE] TipoPago.java
                [FILE] TipoUsuario.java
                [FILE] Turno.java
                [FILE] Usuario.java
                [FILE] ValidadorEmail.java
              [DIR] dtos
                [FILE] BloqueoHorarioDto.java
                [FILE] ClienteDto.java
                [FILE] MaterialDto.java
                [FILE] PagoDto.java
                [FILE] ServicioDto.java
                [FILE] TurnoDto.java
                [FILE] UsuarioDto.java
              [DIR] presentadores
                [FILE] Command.java
                [FILE] Commands.java
                [FILE] ConexionNavegador.java
                [FILE] GlobalExceptionHandler.java
                [FILE] PresentadorAcceso.java
                [FILE] PresentadorAgenda.java
                [FILE] PresentadorCliente.java
                [FILE] PresentadorPago.java
                [FILE] PresentadorStudio.java
              [FILE] WebappApplication.java
      [DIR] resources
    [DIR] test
  [DIR] target

# Files Content

## src\main\java\com\kinastudio\webapp\dominio\Cliente.java <a id="Cliente_java"></a> 🔄 **[RECENTLY MODIFIED]**

### Dependencies

- `java.math.BigDecimal`
- `java.util.ArrayList`
- `com.fasterxml.jackson.annotation.JsonIgnore`
- `jakarta.persistence.Column`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.OneToMany`
- `jakarta.persistence.Entity`
- `jakarta.persistence.Table`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombreCompleto;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false, unique = true)
    private String telefono;

    @Column(precision = 10, scale = 2)
    private BigDecimal saldoAFavor = BigDecimal.ZERO;

    @Column(length = 1000)
    private String notas;

    @OneToMany(mappedBy = "cliente")
    @JsonIgnore
    private ArrayList<Turno> turnos = new ArrayList<>();

    public Cliente(){}

    public Cliente(String nombreCompleto, String email, String telefono, String notas){
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.telefono = telefono;
        this.notas = notas;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public BigDecimal getSaldoAFavor() {
        return saldoAFavor;
    }

    public void setSaldoAFavor(BigDecimal saldoAFavor) {
        this.saldoAFavor = saldoAFavor;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public ArrayList<Turno> getTurnos() {
        return turnos;
    }
}

## pom.xml <a id="pom_xml"></a>

<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>4.1.2</version>
		<relativePath/> <!-- lookup parent from repository -->
	</parent>
	<groupId>com.kinastudio</groupId>
	<artifactId>webapp</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<name/>
	<description/>
	<url/>
	<licenses>
		<license/>
	</licenses>
	<developers>
		<developer/>
	</developers>
	<scm>
		<connection/>
		<developerConnection/>
		<tag/>
		<url/>
	</scm>
	<properties>
		<java.version>25</java.version> <sonar.coverage.exclusions>**/WebappApplication.java,**/config/**,**/dtos/**,**/presentadores/**,**/dominio/Caja.java,**/dominio/Cliente.java,**/dominio/Material.java,**/dominio/Notificacion.java,**/dominio/Pago.java,**/dominio/Turno.java,**/dominio/Servicio.java,**/dominio/Comision.java</sonar.coverage.exclusions>
	</properties>
	<dependencies>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc</artifactId>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-devtools</artifactId>
			<scope>runtime</scope>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>org.projectlombok</groupId>
			<artifactId>lombok</artifactId>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>

		<dependency>
        	<groupId>org.springframework.boot</groupId>
        	<artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

		<dependency>
  			<groupId>org.springframework.boot</groupId>
  			<artifactId>spring-boot-starter-security</artifactId>
		</dependency>

		<dependency>
  			<groupId>com.microsoft.sqlserver</groupId>
  			<artifactId>mssql-jdbc</artifactId>
  			<scope>runtime</scope>
		</dependency>

		<dependency>
    		<groupId>com.h2database</groupId>
    		<artifactId>h2</artifactId>
    		<scope>test</scope>
		</dependency>

		<dependency>
    		<groupId>org.springframework.boot</groupId>
    		<artifactId>spring-boot-starter-mail</artifactId>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
			</plugin>
			<plugin>
    			<groupId>org.jacoco</groupId>
    			<artifactId>jacoco-maven-plugin</artifactId>
    			<version>0.8.14</version>
    			<executions>
        			<execution>
            		<goals>
                		<goal>prepare-agent</goal>
            		</goals>
        			</execution>
        			<execution>
            		<id>report</id>
            		<phase>verify</phase>
            		<goals>
                		<goal>report</goal>
            		</goals>
        			</execution>
    			</executions>
			</plugin>
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-compiler-plugin</artifactId>
				<executions>
					<execution>
						<id>default-compile</id>
						<phase>compile</phase>
						<goals>
							<goal>compile</goal>
						</goals>
						<configuration>
							<annotationProcessorPaths>
								<path>
									<groupId>org.projectlombok</groupId>
									<artifactId>lombok</artifactId>
								</path>
							</annotationProcessorPaths>
						</configuration>
					</execution>
					<execution>
						<id>default-testCompile</id>
						<phase>test-compile</phase>
						<goals>
							<goal>testCompile</goal>
						</goals>
						<configuration>
							<annotationProcessorPaths>
								<path>
									<groupId>org.projectlombok</groupId>
									<artifactId>lombok</artifactId>
								</path>
							</annotationProcessorPaths>
						</configuration>
					</execution>
				</executions>
			</plugin>
		</plugins>
	</build>

</project>

## src\main\java\com\kinastudio\webapp\dtos\ClienteDto.java <a id="ClienteDto_java"></a> 🔄 **[RECENTLY MODIFIED]**

### Dependencies

- `java.math.BigDecimal`
- `java.util.ArrayList`
- `com.kinastudio.webapp.dominio.Cliente`

package com.kinastudio.webapp.dtos;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.kinastudio.webapp.dominio.Cliente;

public class ClienteDto {
    private Long id;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private String notas;
    private BigDecimal saldoAFavor;
    private ArrayList<TurnoDto> turnos;

    public ClienteDto(Cliente cliente) {
        this.id = cliente.getId();
        this.nombreCompleto = cliente.getNombreCompleto();
        this.email = cliente.getEmail();
        this.telefono = cliente.getTelefono();
        this.notas = cliente.getNotas();
        this.saldoAFavor = cliente.getSaldoAFavor();
        this.turnos = cliente.getTurnos().stream().map(TurnoDto::new).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getNotas() {
        return notas;
    }

    public BigDecimal getSaldoAFavor() {
        return saldoAFavor;
    }

    public ArrayList<TurnoDto> getTurnos() {
        return turnos;
    }
}

## src\main\java\com\kinastudio\webapp\dominio\BloqueoHorario.java <a id="BloqueoHorario_java"></a>

### Dependencies

- `java.time.LocalDate`
- `java.time.LocalTime`
- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.JoinColumn`
- `jakarta.persistence.ManyToOne`
- `jakarta.persistence.Table`

package com.kinastudio.webapp.dominio;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Franja horaria de un día en la que una esteticista no atiende (feriado, licencia, trámite).
 * Mientras exista, no se pueden agendar turnos suyos que se superpongan con [horaInicio, horaFin).
 * /
@Entity
@Table(name = "bloqueo_horario")
public class BloqueoHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_esteticista", nullable = false)
    private Usuario esteticista;

    @Column(name = "motivo", length = 100)
    private String motivo;

    protected BloqueoHorario() {
    }

    public BloqueoHorario(Usuario esteticista, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo) {
        this.esteticista = esteticista;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.motivo = motivo;
    }

    public long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public Usuario getEsteticista() {
        return esteticista;
    }

    public String getMotivo() {
        return motivo;
    }
}
## src\main\java\com\kinastudio\webapp\dominio\SistemaAgenda.java <a id="SistemaAgenda_java"></a> 🔄 **[RECENTLY MODIFIED]**

### Dependencies

- `java.math.BigDecimal`
- `java.math.RoundingMode`
- `java.time.Duration`
- `java.time.LocalDate`
- `java.time.LocalDateTime`
- `java.time.LocalTime`
- `java.util.List`
- `org.springframework.scheduling.annotation.Scheduled`
- `org.springframework.stereotype.Service`
- `com.kinastudio.webapp.dominio.excepciones.ClienteException`
- `com.kinastudio.webapp.dominio.excepciones.PagoException`
- `com.kinastudio.webapp.dominio.excepciones.TurnoException`
- `com.kinastudio.webapp.dominio.repositorios.BloqueoHorarioRepository`
- `com.kinastudio.webapp.dominio.repositorios.ClienteRepository`
- `com.kinastudio.webapp.dominio.repositorios.PagoRepository`
- `com.kinastudio.webapp.dominio.repositorios.ServicioRepository`
- `com.kinastudio.webapp.dominio.repositorios.TurnoRepository`
- `com.kinastudio.webapp.dominio.repositorios.UsuarioRepository`
- `org.springframework.transaction.annotation.Transactional`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.math.RoundingMode;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.BloqueoHorarioRepository;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class SistemaAgenda {

    private static final int PLAZO_VENCIMIENTO_HORAS = 24;
    private static final int PLAZO_CANCELACION_HORAS = 24;
    // Por ahora un turno tiene que terminar a esta hora como máximo (pendiente de definir con Camila)
    private static final LocalTime HORA_LIMITE = LocalTime.of(23, 0);
    // Para el turno que se está creando: todavía no hay un id que excluir al buscar solapamientos
    private static final long SIN_TURNO = -1L;

    private static final int MAXIMO_MOTIVO = 100;

    private final SistemaStudio sistemaStudio;
    private final TurnoRepository turnoRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;
    private final BloqueoHorarioRepository bloqueoHorarioRepository;

    public SistemaAgenda(TurnoRepository turnoRepository, PagoRepository pagoRepository,
                        UsuarioRepository usuarioRepository, ServicioRepository servicioRepository,
                        ClienteRepository clienteRepository, BloqueoHorarioRepository bloqueoHorarioRepository, SistemaStudio sistemaStudio) {
        this.turnoRepository = turnoRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
        this.bloqueoHorarioRepository = bloqueoHorarioRepository;
        this.sistemaStudio = sistemaStudio;
    }

    @Transactional
    public Turno crearTurno(LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio,
        String nombreCliente, String mailCliente, String telefonoCliente, Integer duracionMin, BigDecimal precioFinal)
        throws TurnoException, ClienteException {
        if(fecha == null || hora == null) {
            throw new TurnoException("La fecha y la hora son obligatorias.");
        }
        if(LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede agendar un turno en el pasado.");
        }
        String telefono = Telefonos.normalizar(telefonoCliente);
        Servicio servicio = servicioRepository.findById(idServicio).orElseThrow(() -> new TurnoException("Servicio no encontrado"));

        if(idEsteticista == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        Usuario esteticista = usuarioRepository.findById(idEsteticista)
            .orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        LocalTime horaFin = calcularHoraFin(servicio, hora, duracionMin);
        validarDisponibilidad(esteticista, fecha, hora, horaFin, SIN_TURNO);
         validarSinBloqueo(esteticista, fecha, hora, horaFin);

        Cliente cliente = clienteRepository.findByTelefono(telefono);
        if(cliente != null) {
            validarDisponibilidadCliente(cliente, fecha, hora, horaFin, SIN_TURNO);
        } else {
            cliente = sistemaStudio.crearCliente(nombreCliente, mailCliente, telefono, null);
        }
        LocalDateTime inicioTurno = LocalDateTime.of(fecha, hora);
        LocalDateTime vencePorPlazo = LocalDateTime.now().plusHours(PLAZO_VENCIMIENTO_HORAS);
        LocalDateTime fechaVencimientoSenia = vencePorPlazo.isBefore(inicioTurno) ? vencePorPlazo : inicioTurno;
        Turno nuevo = new Turno(fecha, hora, esteticista, servicio, calcularPrecio(servicio, precioFinal), cliente,
            cliente.getNombreCompleto(), cliente.getEmail(), cliente.getTelefono(), fechaVencimientoSenia, horaFin);
        aplicarSaldoAFavor(nuevo, cliente);
        cliente.getTurnos().add(nuevo);
        return turnoRepository.save(nuevo);
    }

    private LocalTime calcularHoraFin(Servicio servicio, LocalTime hora, Integer duracionMin) throws TurnoException {
        int duracion = duracionMin != null ? duracionMin : servicio.getTiempoEstimado();
        if(duracion <= 0) {
            throw new TurnoException("La duración debe ser mayor a cero.");
        }
        if(hora.toSecondOfDay() + duracion * 60L > HORA_LIMITE.toSecondOfDay()) {
            throw new TurnoException("El turno tiene que terminar a las " + HORA_LIMITE + " como máximo.");
        }
        return hora.plusMinutes(duracion);
    }

    private BigDecimal calcularPrecio(Servicio servicio, BigDecimal precioFinal) throws TurnoException {
        BigDecimal precio = precioFinal != null ? precioFinal : servicio.getPrecioBase();
        if(precio.signum() <= 0) {
            throw new TurnoException("El precio debe ser mayor a cero.");
        }
        return precio;
    }

    public List<Turno> listarTurnos(LocalDate desde, LocalDate hasta, Long idEsteticista,
                                String nombreUsuarioLogueado) throws TurnoException {
        if(desde == null || hasta == null) {
            throw new TurnoException("Las fechas desde y hasta son obligatorias.");
        }
        if(desde.isAfter(hasta)) {
            throw new TurnoException("La fecha desde no puede ser posterior a la fecha hasta.");
        }
        Usuario logueado = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuarioLogueado);
        if(logueado == null) {
            throw new TurnoException("Usuario no encontrado");
        }
        //la esteticista solo ve su propia agenda
        if(logueado.getRol() == TipoUsuario.ESTETICISTA) {
            idEsteticista = logueado.getId();
        }
        if(idEsteticista == null) {
            return turnoRepository.findByFechaBetweenOrderByFechaAscHoraAsc(desde, hasta);
        }
        return turnoRepository.findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraAsc(idEsteticista, desde, hasta);
    }

    public Turno modificarTurno(long id, LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio,
        Integer duracionMin) throws TurnoException {
        Turno turno = turnoRepository.findById(id).orElseThrow(() -> new TurnoException("Turno no encontrado"));
        if(turno.getEstado() != Estado.SIN_CONFIRMAR && turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se pueden modificar turnos sin confirmar o confirmados.");
        }
        if(fecha == null || hora == null) {
            throw new TurnoException("La fecha y la hora son obligatorias.");
        }
        if(LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede mover un turno al pasado.");
        }
        Servicio servicio = servicioRepository.findById(idServicio).orElseThrow(() -> new TurnoException("Servicio no encontrado"));
        if(idEsteticista == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        Usuario esteticista = usuarioRepository.findById(idEsteticista).orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        boolean cambiaServicio = turno.getServicio().getId() != servicio.getId();
        Integer duracion = duracionMin;
        if (duracion == null && !cambiaServicio) {
            duracion = (int) Duration.between(turno.getHora(), turno.getHoraFin()).toMinutes();
        }
        LocalTime horaFin = calcularHoraFin(servicio, hora, duracion);
        validarDisponibilidad(esteticista, fecha, hora, horaFin, turno.getId());
        validarSinBloqueo(esteticista, fecha, hora, horaFin);
        if(turno.getCliente() != null) {
            validarDisponibilidadCliente(turno.getCliente(), fecha, hora, horaFin, turno.getId());
        }
        if (cambiaServicio) {
            turno.setPrecioFinal(servicio.getPrecioBase());
        }
        turno.setFecha(fecha);
        turno.setHora(hora);
        turno.setEsteticista(esteticista);
        turno.setServicio(servicio);
        turno.setHoraFin(horaFin);
        return turnoRepository.save(turno);
    }

    @Transactional
    public Turno cancelarTurno(long id, boolean devolverSenia) throws TurnoException {
        Turno turno = turnoRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Turno no encontrado"));
        if(turno.getEstado() != Estado.SIN_CONFIRMAR && turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se pueden cancelar turnos sin confirmar o confirmados.");
        }
        BigDecimal senia = turno.totalPagado();
        LocalDateTime inicioTurno = LocalDateTime.of(turno.getFecha(), turno.getHora());
        boolean conAnticipacion = LocalDateTime.now().plusHours(PLAZO_CANCELACION_HORAS).isBefore(inicioTurno);
        if(senia.signum() == 0) {
            if(devolverSenia) {
                throw new TurnoException("El turno no tiene seña para devolver.");
            }
            turno.setDestinoSenia(DestinoSenia.SIN_SENIA);
        } else if(!conAnticipacion) {
        if(devolverSenia) {
            throw new TurnoException("La seña solo se devuelve si se cancela con más de 24 horas de anticipación.");
        }
        // se retiene la seña (50% del precio); lo que pagó de más pasa a saldo a favor
        BigDecimal seniaRetenida = turno.getPrecioFinal()
            .divide(BigDecimal.valueOf(2), 2, RoundingMode.UP)
            .min(senia);
        BigDecimal extra = senia.subtract(seniaRetenida);
        if(extra.signum() > 0) {
            Cliente cliente = turno.getCliente();
            if(cliente == null) {
                throw new TurnoException("El turno no tiene una clienta asociada para acreditarle el saldo a favor.");
            }
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(extra));
            clienteRepository.save(cliente);
        }
        turno.setDestinoSenia(DestinoSenia.RETENIDA);
    } else if(devolverSenia) {
            turno.setDestinoSenia(DestinoSenia.DEVUELTA);
        } else {
            Cliente cliente = turno.getCliente();
            if(cliente == null) {
                throw new TurnoException("El turno no tiene una clienta asociada para acreditarle el saldo a favor.");
            }
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(senia));
            clienteRepository.save(cliente);
            turno.setDestinoSenia(DestinoSenia.SALDO_A_FAVOR);
        }
        turno.setEstado(Estado.CANCELADO);
        return turnoRepository.save(turno);
    }

    // Si la clienta tiene saldo a favor, se usa solo como seña (como mucho, el precio del turno).
    // Si no llega al 50%, el turno sigue sin confirmar y paga el resto de la seña.
    private void aplicarSaldoAFavor(Turno turno, Cliente cliente) throws TurnoException {
        BigDecimal saldo = cliente.getSaldoAFavor();
        if(saldo == null) {
            return;
        }
        BigDecimal monto = saldo.min(turno.getPrecioFinal());
        if(monto.signum() <= 0) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();
        try {
            turno.registrarPago(MetodoPago.SALDO_A_FAVOR, monto, ahora, TipoPago.SENA, ahora);
        } catch(PagoException e) {
            throw new TurnoException(e.getMessage());
        }
        cliente.setSaldoAFavor(saldo.subtract(monto));
        clienteRepository.save(cliente);
    }

    @Scheduled(cron = "0 */15 * * * *")
    @Transactional
    public void borrarTurnosSinConfirmarVencidos() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Turno> yaEmpezados = turnoRepository
        .findByEstadoAndFechaLessThanEqual(Estado.SIN_CONFIRMAR, ahora.toLocalDate()).stream()
        .filter(t -> t.empezo(ahora) && t.getPagos().isEmpty())
        .toList();
        yaEmpezados.forEach(t -> {
        t.setEstado(Estado.CANCELADO);
        t.setDestinoSenia(DestinoSenia.SIN_SENIA);
        });
        turnoRepository.saveAll(yaEmpezados);
        List<Turno> vencidos = turnoRepository
            .findByEstadoAndFechaVencimientoSeniaBefore(Estado.SIN_CONFIRMAR, ahora);
        List<Turno> aBorrar = vencidos.stream()
            .filter(t -> t.getPagos().isEmpty())
            .toList();

        turnoRepository.deleteAll(aBorrar);
        // Los vencidos con una seña parcial (pagada con saldo a favor) no se borran:
        // el saldo vuelve a la clienta y el turno queda cancelado
        List<Turno> conSeniaParcial = vencidos.stream()
            .filter(t -> !t.getPagos().isEmpty())
            .toList();
        for(Turno t : conSeniaParcial) {
            Cliente cliente = t.getCliente();
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(t.totalPagado()));
            clienteRepository.save(cliente);
            t.setEstado(Estado.CANCELADO);
            t.setDestinoSenia(DestinoSenia.SALDO_A_FAVOR);
        }
        turnoRepository.saveAll(conSeniaParcial);
    }

    // Marca como realizados los turnos confirmados que ya empezaron y están pagados por completo
    // (el saldo se puede registrar antes de la hora del turno).
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void marcarTurnosRealizados() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Turno> candidatos = turnoRepository.findByEstadoAndFechaLessThanEqual(Estado.CONFIRMADO, ahora.toLocalDate());
        List<Turno> cambiados = candidatos.stream()
            .filter(t -> t.pasarARealizadoSiCorresponde(ahora))
            .toList();
        turnoRepository.saveAll(cambiados);
    }

    // La admin marca que la clienta no vino. La seña queda retenida salvo que elija otra cosa.
    @Transactional
    public Turno marcarNoAsistio(long id, DestinoSenia destinoSenia) throws TurnoException {
        Turno turno = turnoRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Turno no encontrado"));
        LocalDateTime ahora = LocalDateTime.now();
        if(turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se puede marcar como no asistió un turno confirmado.");
        }
        if(!turno.empezo(ahora)) {
            throw new TurnoException("Todavía no se puede marcar como no asistió: el turno no empezó.");
        }
        if(turno.totalPagado().compareTo(turno.getPrecioFinal()) >= 0) {
            throw new TurnoException("El turno ya está pagado por completo, no se puede marcar como no asistió.");
        }
        DestinoSenia destino = destinoSenia == null ? DestinoSenia.RETENIDA : destinoSenia;
        if(destino != DestinoSenia.RETENIDA && destino != DestinoSenia.DEVUELTA && destino != DestinoSenia.SALDO_A_FAVOR) {
            throw new TurnoException("Destino de la seña inválido: puede quedar retenida, devuelta o pasar a saldo a favor.");
        }
        if(destino == DestinoSenia.SALDO_A_FAVOR) {
            Cliente cliente = turno.getCliente();
            if(cliente == null) {
                throw new TurnoException("El turno no tiene una clienta asociada para acreditarle el saldo a favor.");
            }
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(turno.totalPagado(TipoPago.SENA)));
            clienteRepository.save(cliente);
        }
        turno.setDestinoSenia(destino);
        turno.setEstado(Estado.NO_ASISTIO);
        return turnoRepository.save(turno);
    }

    public BloqueoHorario crearBloqueo(Long idEsteticista, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
        String motivo, String nombreUsuarioLogueado) throws TurnoException {
        Usuario logueado = usuarioLogueado(nombreUsuarioLogueado);
        Long idDestino = idEsteticista;
        if(logueado.getRol() == TipoUsuario.ESTETICISTA) {
            if(idEsteticista != null && !idEsteticista.equals(logueado.getId())) {
                throw new TurnoException("Solo podés bloquear tu propia agenda.");
            }
            idDestino = logueado.getId();
        }
        if(idDestino == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        if(fecha == null || horaInicio == null || horaFin == null) {
            throw new TurnoException("La fecha, la hora de inicio y la hora de fin son obligatorias.");
        }
        if(!horaFin.isAfter(horaInicio)) {
            throw new TurnoException("La hora de fin tiene que ser posterior a la de inicio.");
        }
        if(LocalDateTime.of(fecha, horaFin).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede bloquear un horario en el pasado.");
        }
        Usuario esteticista = usuarioRepository.findById(idDestino)
            .orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        if(turnoRepository.contarSolapamientos(esteticista.getId(), fecha, horaInicio, horaFin,
            Estado.CANCELADO, SIN_TURNO) > 0) {
            throw new TurnoException("Hay turnos agendados en ese horario. Reprogramalos o cancelalos antes de bloquearlo.");
        }
        if(bloqueoHorarioRepository.contarSolapamientos(esteticista.getId(), fecha, horaInicio, horaFin) > 0) {
            throw new TurnoException("Ya hay un horario bloqueado que se superpone con ese.");
        }
        String motivoLimpio = motivo == null || motivo.isBlank() ? null : motivo.trim();
        if(motivoLimpio != null && motivoLimpio.length() > MAXIMO_MOTIVO) {
        throw new TurnoException("El motivo no puede superar los " + MAXIMO_MOTIVO + " caracteres.");
        }
        return bloqueoHorarioRepository.save(new BloqueoHorario(esteticista, fecha, horaInicio, horaFin, motivoLimpio));
    }

    public List<BloqueoHorario> listarBloqueos(LocalDate desde, LocalDate hasta, Long idEsteticista,
                                String nombreUsuarioLogueado) throws TurnoException {
        if(desde == null || hasta == null) {
            throw new TurnoException("Las fechas desde y hasta son obligatorias.");
        }
        if(desde.isAfter(hasta)) {
            throw new TurnoException("La fecha desde no puede ser posterior a la fecha hasta.");
        }
        Usuario logueado = usuarioLogueado(nombreUsuarioLogueado);
        //la esteticista solo ve sus propios bloqueos
        Long idFiltro = logueado.getRol() == TipoUsuario.ESTETICISTA ? logueado.getId() : idEsteticista;
        if(idFiltro == null) {
            return bloqueoHorarioRepository.findByFechaBetweenOrderByFechaAscHoraInicioAsc(desde, hasta);
        }
        return bloqueoHorarioRepository.findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(idFiltro, desde, hasta);
    }

    public void eliminarBloqueo(long id, String nombreUsuarioLogueado) throws TurnoException {
        Usuario logueado = usuarioLogueado(nombreUsuarioLogueado);
        BloqueoHorario bloqueo = bloqueoHorarioRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Bloqueo no encontrado"));
        if(logueado.getRol() == TipoUsuario.ESTETICISTA && !bloqueo.getEsteticista().getId().equals(logueado.getId())) {
            throw new TurnoException("Solo podés eliminar los bloqueos de tu propia agenda.");
        }
        bloqueoHorarioRepository.delete(bloqueo);
    }

    private Usuario usuarioLogueado(String nombreUsuario) throws TurnoException {
        Usuario logueado = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if(logueado == null) {
            throw new TurnoException("Usuario no encontrado");
        }
        return logueado;
    }




// MÉTODOS DE VALIDACIONES

     private void validarDisponibilidad(Usuario esteticista, LocalDate fecha, LocalTime hora, LocalTime horaFin, long idTurnoExcluido) throws TurnoException {
        long solapados = turnoRepository.contarSolapamientos(esteticista.getId(), fecha, hora, horaFin,
            Estado.CANCELADO, idTurnoExcluido);
        if(solapados > 0) {
            throw new TurnoException("La esteticista ya tiene un turno en ese horario.");
        }
    }

    private void validarSinBloqueo(Usuario esteticista, LocalDate fecha, LocalTime hora, LocalTime horaFin) throws TurnoException {
        if(bloqueoHorarioRepository.contarSolapamientos(esteticista.getId(), fecha, hora, horaFin) > 0) {
            throw new TurnoException("La esteticista tiene ese horario bloqueado.");
        }
    }

    private void validarDisponibilidadCliente(Cliente cliente, LocalDate fecha, LocalTime hora, LocalTime horaFin, long idTurnoExcluido) throws TurnoException {
        long solapados = turnoRepository.contarSolapamientosDeCliente(cliente.getId(), fecha, hora, horaFin,
            Estado.CANCELADO, idTurnoExcluido);
        if(solapados > 0) {
            throw new TurnoException("La clienta ya tiene un turno en ese horario.");
        }
    }

    private void validarEsteticistaHabilitada(Servicio servicio, Usuario esteticista) throws TurnoException {
    boolean habilitada = servicio.getEsteticistasHabilitadas().stream().anyMatch(e -> e.getId().equals(esteticista.getId()));
    if(!habilitada) {
        throw new TurnoException("La esteticista no está habilitada para este servicio.");
        }
    }
}
## src\main\java\com\kinastudio\webapp\dtos\BloqueoHorarioDto.java <a id="BloqueoHorarioDto_java"></a>

### Dependencies

- `java.time.LocalDate`
- `java.time.LocalTime`
- `com.kinastudio.webapp.dominio.BloqueoHorario`

package com.kinastudio.webapp.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import com.kinastudio.webapp.dominio.BloqueoHorario;

public record BloqueoHorarioDto(
        long id,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        Long idEsteticista,
        String nombreEsteticista,
        String motivo) {

    public BloqueoHorarioDto(BloqueoHorario bloqueo) {
        this(bloqueo.getId(),
                bloqueo.getFecha(),
                bloqueo.getHoraInicio(),
                bloqueo.getHoraFin(),
                bloqueo.getEsteticista().getId(),
                bloqueo.getEsteticista().getNombreCompleto(),
                bloqueo.getMotivo());
    }
}
## .gitignore <a id="gitignore"></a>

HELP.md
target/
.mvn/wrapper/maven-wrapper.jar
!**/src/main/**/target/
!**/src/test/**/target/

### STS ###
.apt_generated
.classpath
.factorypath
.project
.settings
.springBeans
.sts4-cache

### IntelliJ IDEA ###
.idea
 * .iws
 * .iml
 * .ipr

### NetBeans ###
/nbproject/private/
/nbbuild/
/dist/
/nbdist/
/.nb-gradle/
build/
!**/src/main/**/build/
!**/src/test/**/build/

### VS Code ###
.vscode/

## src\main\java\com\kinastudio\webapp\dominio\repositorios\BloqueoHorarioRepository.java <a id="BloqueoHorarioRepository_java"></a>

### Dependencies

- `java.time.LocalDate`
- `java.time.LocalTime`
- `java.util.List`
- `org.springframework.data.jpa.repository.JpaRepository`
- `org.springframework.data.jpa.repository.Query`
- `org.springframework.data.repository.query.Param`
- `com.kinastudio.webapp.dominio.BloqueoHorario`

package com.kinastudio.webapp.dominio.repositorios;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kinastudio.webapp.dominio.BloqueoHorario;

public interface BloqueoHorarioRepository extends JpaRepository<BloqueoHorario, Long> {

    List<BloqueoHorario> findByFechaBetweenOrderByFechaAscHoraInicioAsc(LocalDate desde, LocalDate hasta);

    List<BloqueoHorario> findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(Long idEsteticista, LocalDate desde, LocalDate hasta);

    /**
 * Cuenta los bloqueos de la esteticista ese dia que se pisan con el horario [horaInicio, horaFin).
 * Un bloqueo que termina justo cuando empieza el otro horario no se cuenta.
 * /
    @Query("""
        select count(b) from BloqueoHorario b
        where b.esteticista.id = :idEsteticista
          and b.fecha = :fecha
          and b.horaInicio < :horaFin
          and b.horaFin > :horaInicio
        """)
    long contarSolapamientos(@Param("idEsteticista") Long idEsteticista,
                             @Param("fecha") LocalDate fecha,
                             @Param("horaInicio") LocalTime horaInicio,
                             @Param("horaFin") LocalTime horaFin);
}
## README.md <a id="README_md"></a>

# Kina Studio

Sistema web de gestión para Kina Studio, un estudio de estética. Centraliza la agenda de turnos, el registro de clientas y sus servicios, los pagos y señas, el cálculo de comisiones y sueldos, el control de stock de materiales y los reportes del negocio.

Proyecto final de la carrera Analista Programador, Universidad ORT Uruguay.

## Equipo

- Emilia García
- Alina Reyes

## Tecnologías

| Capa | Tecnología |
|---|---|
| Back-end | Java con Spring Boot (API REST) |
| Front-end | React |
| Base de datos | Relacional (a definir: PostgreSQL o MySQL) |
| Integraciones | Mercado Pago (pago de la seña), servicio de mail (confirmaciones y recordatorios) |
| Hosting | Azure |
| Gestión | GitHub (código) y Jira (tareas y horas) |

## Estructura del repositorio

```
kinaStudio-springboot/
├── backend/     API REST en Spring Boot (un paquete por módulo)
├── frontend/    Aplicación web en React
├── docs/        Documentación del proyecto
├── README.md
└── CONVENCIONES.md
```

Las carpetas `backend/` y `frontend/` se crean cuando se genere cada proyecto.

## Cómo levantar el proyecto

Pendiente: se completa cuando exista el proyecto base.

Requisitos previstos: Java (versión a definir), Node.js, y la base de datos elegida.

## Cómo trabajamos

Las reglas de nombres, commits, ramas y Pull Requests están en [CONVENCIONES.md](CONVENCIONES.md). Resumen:

- `main` siempre está estable y no se sube código directo.
- Cada funcionalidad se desarrolla en una rama propia (`feature/rf14-agendar-turno`).
- Todo cambio llega a `main` mediante un Pull Request revisado por la otra integrante.
- Cada commit indica el requerimiento que cubre (`RF.14: valida solapamiento de turnos`).

## Estado

En desarrollo. Sprint actual: ver tablero de Jira.

## src\main\java\com\kinastudio\webapp\config\AdministradorInicial.java <a id="AdministradorInicial_java"></a>

### Dependencies

- `org.slf4j.LoggerFactory`
- `org.springframework.beans.factory.annotation.Value`
- `org.springframework.boot.ApplicationArguments`
- `org.springframework.boot.ApplicationRunner`
- `org.springframework.stereotype.Component`
- `org.slf4j.Logger`
- `com.kinastudio.webapp.dominio.Fachada`
- `com.kinastudio.webapp.dominio.excepciones.UsuarioException`

package com.kinastudio.webapp.config;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;

import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.excepciones.UsuarioException;

/**
 * Crea el primer administrador al arrancar la app, a partir de variables de entorno.
 * Si no están definidas, no hace nada.
 * /
@Component
public class AdministradorInicial implements ApplicationRunner {

    private final Fachada fachada;

    @Value("${KINA_ADMIN_EMAIL:}")
    private String email;

    @Value("${KINA_ADMIN_PASSWORD:}")
    private String password;

    private static final Logger log = LoggerFactory.getLogger(AdministradorInicial.class);

    public AdministradorInicial(Fachada fachada) {
        this.fachada = fachada;
    }

    @Override
    public void run(ApplicationArguments args) throws UsuarioException {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        try{
          fachada.registrarAdministradorInicial(email, "admin", password, "Administrador");
        } catch (UsuarioException e){
            log.warn("No se creó el administrador inicial: {}", e.getMessage());
        }

    }
}
## src\main\java\com\kinastudio\webapp\dominio\Caja.java <a id="Caja_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.util.List`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.util.List;

public class Caja {
    private BigDecimal total;
    private List<Pago> pagos;

    public Caja(BigDecimal total, List<Pago> pagos){
        this.total = total;
        this.pagos = pagos;
    }
}

## src\main\java\com\kinastudio\webapp\dominio\Categoria.java <a id="Categoria_java"></a>

package com.kinastudio.webapp.dominio;

public enum Categoria {
    NAILS,
    LASHES,
    CEJAS,
    LIMPIEZA
}

## src\main\java\com\kinastudio\webapp\dominio\Comision.java <a id="Comision_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDate`
- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.Table`
- `jakarta.persistence.Transient`

package com.kinastudio.webapp.dominio;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "comision")
public class Comision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column (name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column (name = "porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentaje;

    @Column (name = "vigente_desde", nullable = false)
    private LocalDate vigenteDesde;

    @Column (name = "tipo_comision", nullable = false, length = 20)
    private String tipoComision; //(porcentaje o monto fijo)

    @Transient
    private Usuario esteticista;

    @Transient
    private Servicio servicio;

}

## src\main\java\com\kinastudio\webapp\dominio\repositorios\ClienteRepository.java <a id="ClienteRepository_java"></a>

### Dependencies

- `java.util.ArrayList`
- `org.springframework.data.jpa.repository.JpaRepository`
- `com.kinastudio.webapp.dominio.Cliente`

package com.kinastudio.webapp.dominio.repositorios;

import java.util.ArrayList;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Cliente findByTelefono(String telefono);
    ArrayList<Cliente> findByNombreCompletoContainingIgnoreCase(String nombre);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdNot(String telefono, Long id);
}
## src\main\java\com\kinastudio\webapp\dominio\excepciones\ClienteException.java <a id="ClienteException_java"></a>

package com.kinastudio.webapp.dominio.excepciones;

public class ClienteException extends Exception{
    public ClienteException(String mensaje){
        super(mensaje);
    }
}

## src\main\java\com\kinastudio\webapp\presentadores\Commands.java <a id="Commands_java"></a>

### Dependencies

- `java.util.ArrayList`
- `java.util.Arrays`
- `java.util.List`

package com.kinastudio.webapp.presentadores;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Contenedor de comandos que se envían al frontend.
 * Representa el contrato explícito: todo endpoint retorna un objeto Commands
 * que contiene una lista de Command.
 *
 * JSON serializado: { "commands": [{"id": "...", "parametro": ...}, ...] }
 */
public class Commands {
    private List<Command> commands;

    private Commands(List<Command> commands) {
        this.commands = new ArrayList<>(commands);
    }

    /**
     * Crea un Commands con cero o más comandos iniciales
     * @param commands Comandos iniciales (puede ser vacío)
     * @return Nueva instancia de Commands
     */
    public static Commands create(Command... commands) {
        return new Commands(Arrays.asList(commands));
    }

    /**
     * Agrega un comando al conjunto
     * @param command Comando a agregar
     * @return Esta instancia (fluent API)
     */
    public Commands add(Command command) {
        this.commands.add(command);
        return this;
    }

    /**
     * Agrega múltiples comandos al conjunto
     * @param commands Comandos a agregar
     * @return Esta instancia (fluent API)
     */
    public Commands add(Command... commands) {
        this.commands.addAll(Arrays.asList(commands));
        return this;
    }

    /**
     * Obtiene la lista de comandos (para serialización JSON)
     * @return Lista de comandos
     */
    public List<Command> getCommands() {
        return commands;
    }

    public void setCommands(List<Command> commands) {
        this.commands = commands;
    }
}

## src\main\java\com\kinastudio\webapp\presentadores\Command.java <a id="Command_java"></a>

package com.kinastudio.webapp.presentadores;

/**
 * Representa un comando individual que se envía al frontend.
 * Cada comando tiene un identificador (id) y un parámetro (dato asociado).
 * 
 * Antes llamado "Respuesta" - renombrado para reflejar mejor su propósito
 * como parte del patrón Command.
 * /
public class Command {
    private String id;
    private Object parametro;

    public Command(String id, Object parametro) {
        this.id = id;
        this.parametro = parametro;
    }

    public Command() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Object getParametro() {
        return parametro;
    }

    public void setParametro(Object parametro) {
        this.parametro = parametro;
    }
}

## src\main\java\com\kinastudio\webapp\dominio\DestinoSenia.java <a id="DestinoSenia_java"></a>

package com.kinastudio.webapp.dominio;

// Qué pasó con la seña cuando se canceló el turno (como lo registra Cami en su Excel)
public enum DestinoSenia {
    SIN_SENIA,
    SALDO_A_FAVOR,
    RETENIDA,
    DEVUELTA
}
## src\main\java\com\kinastudio\webapp\config\ConfiguracionCors.java <a id="ConfiguracionCors_java"></a>

### Dependencies

- `java.util.List`
- `org.springframework.beans.factory.annotation.Value`
- `org.springframework.context.annotation.Bean`
- `org.springframework.context.annotation.Configuration`
- `org.springframework.web.cors.CorsConfiguration`
- `org.springframework.web.cors.CorsConfigurationSource`
- `org.springframework.web.cors.UrlBasedCorsConfigurationSource`

package com.kinastudio.webapp.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Permite que el front-end (otro origen, por ejemplo http://localhost:5173)
 * llame a esta API desde el navegador, enviando la cookie de sesión.
 * Los orígenes permitidos se configuran con la propiedad kina.cors.origenes
 * (lista separada por comas). Por defecto: el servidor de desarrollo de Vite.
 * /
@Configuration
public class ConfiguracionCors {

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${kina.cors.origenes:http://localhost:5173}") List<String> origenes) {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(origenes);
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Content-Type", "X-CSRF-TOKEN"));
        // Necesario para que el navegador envíe y reciba la cookie de sesión
        configuracion.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
}

## src\main\java\com\kinastudio\webapp\presentadores\ConexionNavegador.java <a id="ConexionNavegador_java"></a>

### Dependencies

- `org.springframework.beans.factory.annotation.Autowired`
- `org.springframework.context.annotation.Scope`
- `org.springframework.stereotype.Component`
- `org.springframework.web.servlet.mvc.method.annotation.SseEmitter`
- `tools.jackson.core.JacksonException`
- `tools.jackson.databind.ObjectMapper`

package com.kinastudio.webapp.presentadores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@Scope("session")
public class ConexionNavegador{

    private final ObjectMapper objectMapper;

    private SseEmitter conexionSSE;

    ConexionNavegador(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void conectarSSE() {
        if (conexionSSE != null) {
            cerrarConexion();
        }
        long timeOut = 30 * 60 * 1000;
        conexionSSE = new SseEmitter(timeOut);

    }
    public void cerrarConexion(){
        try{
            if(conexionSSE!=null){
                conexionSSE.complete();
                conexionSSE = null;
            }
        }catch(Exception e){}
    }

    public SseEmitter getConexionSSE() {
        return conexionSSE;
    }

    public void enviarJSON(Object informacion) {
        try {
            String json = new ObjectMapper().writeValueAsString(informacion);
            enviarMensaje(json);
        } catch (JacksonException e) {
            System.out.println("Error al convertir a JSON:" + e.getMessage());

        }

    }
    public void enviarMensaje(String mensaje) {

	if(conexionSSE==null) return;
        try {
	     	conexionSSE.send(mensaje);

	} catch (Throwable e) {
            System.out.println("Error al enviar mensaje:" + e.getMessage());
            cerrarConexion();
	}
    }



}
## src\main\java\com\kinastudio\webapp\dominio\Material.java <a id="Material_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.EnumType`
- `jakarta.persistence.Enumerated`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.Table`

package com.kinastudio.webapp.dominio;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "materiales")
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column (nullable = false, length = 100)
    private String nombre;

    @Column (nullable = false)
    private int stock;

    @Column (name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column (nullable = false, length = 100)
    private String marca;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false, length = 100)
    private Categoria categoria;

    @Column (nullable = false)
    private int umbralMinimo;

    protected Material() {
    }

    public Material(String nombre, int stock, BigDecimal precioUnitario, String marca, Categoria categoria, int umbralMinimo){
        this.nombre = nombre;
        this.stock = stock;
        this.precioUnitario = precioUnitario;
        this.marca = marca;
        this.categoria = categoria;
        this.umbralMinimo = umbralMinimo;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public int getUmbralMinimo() {
        return umbralMinimo;
    }

    public void setUmbralMinimo(int umbralMinimo) {
        this.umbralMinimo = umbralMinimo;
    }
}

## src\main\java\com\kinastudio\webapp\dtos\MaterialDto.java <a id="MaterialDto_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `com.kinastudio.webapp.dominio.Categoria`
- `com.kinastudio.webapp.dominio.Material`

package com.kinastudio.webapp.dtos;

import java.math.BigDecimal;

import com.kinastudio.webapp.dominio.Categoria;
import com.kinastudio.webapp.dominio.Material;

/**
 * Datos de un material que se mandan al front.
 * Es un record: Java arma solo el constructor, los getters, equals y toString,
 * así no se repiten los getters y setters de la entidad Material.
 * /
public record MaterialDto(
        long id,
        String nombre,
        int stock,
        BigDecimal precioUnitario,
        String marca,
        Categoria categoria,
        int umbralMinimo) {

    public MaterialDto(Material material) {
        this(material.getId(),
                material.getNombre(),
                material.getStock(),
                material.getPrecioUnitario(),
                material.getMarca(),
                material.getCategoria(),
                material.getUmbralMinimo());
    }
}

## src\main\java\com\kinastudio\webapp\dominio\Fachada.java <a id="Fachada_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDate`
- `java.time.LocalDateTime`
- `java.time.LocalTime`
- `java.util.List`
- `org.springframework.stereotype.Component`
- `com.kinastudio.webapp.dominio.excepciones.ClienteException`
- `com.kinastudio.webapp.dominio.excepciones.MaterialException`
- `com.kinastudio.webapp.dominio.excepciones.PagoException`
- `com.kinastudio.webapp.dominio.excepciones.ServicioException`
- `com.kinastudio.webapp.dominio.excepciones.TurnoException`
- `com.kinastudio.webapp.dominio.excepciones.UsuarioException`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Component;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.MaterialException;
import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.excepciones.ServicioException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.excepciones.UsuarioException;

@Component
public class Fachada {

    private final SistemaStudio sistemaStudio;
    private final SistemaAcceso sistemaAcceso;
    private final SistemaAgenda sistemaAgenda;
    private final SistemaPago sistemaPago;

    public Fachada(SistemaStudio sistemaStudio, SistemaAcceso sistemaAcceso,
                   SistemaAgenda sistemaAgenda, SistemaPago sistemaPago) {
        this.sistemaStudio = sistemaStudio;
        this.sistemaAcceso = sistemaAcceso;
        this.sistemaAgenda = sistemaAgenda;
        this.sistemaPago = sistemaPago;
    }

    public List<Usuario> listarEsteticistas() throws UsuarioException {
        return sistemaAcceso.listarEsteticistas();
    }

    public Usuario modificarUsuario(String nombreUsuario, String email, String nombreCompleto, String comentario) throws UsuarioException{
        return sistemaAcceso.modificarUsuario(nombreUsuario, email, nombreCompleto, comentario);
    }

    public Usuario obtenerUsuario(String nombreUsuario) throws UsuarioException {
        return sistemaAcceso.obtenerUsuario(nombreUsuario);
    }

    public Usuario registrarEsteticista(String email, String nombreUsuario, String password,
                                        String nombreCompleto) throws UsuarioException {
        return sistemaAcceso.crearUsuario(email, nombreUsuario, password, nombreCompleto, TipoUsuario.ESTETICISTA);
    }

    public Usuario registrarAdministradorInicial(String email, String nombreUsuario, String password,
                                                 String nombreCompleto) throws UsuarioException {
        return sistemaAcceso.crearUsuario(email, nombreUsuario, password, nombreCompleto, TipoUsuario.ADMINISTRADOR);
    }

    public void cambiarPassword(String nombreUsuario, String passwordActual, String nuevaPassword) throws UsuarioException{
        sistemaAcceso.cambiarPassword(nombreUsuario, passwordActual, nuevaPassword);
    }

    public void solicitarRecuperacionPassword(String email) throws UsuarioException{
        sistemaAcceso.solicitarRecuperacionPassword(email);
    }

    public void restablecerPassword(String token, String password) throws UsuarioException{
        sistemaAcceso.restablecerPassword(token, password);
    }

    public Cliente crearCliente(String nombreCompleto, String email, String telefono, String notas) throws ClienteException {
        return sistemaStudio.crearCliente(nombreCompleto, email, telefono, notas);
    }

    public List<Cliente> listarClientes() throws ClienteException {
        return sistemaStudio.listarClientes();
    }

    public Cliente buscarCliente(Long id) throws ClienteException {
        return sistemaStudio.buscarCliente(id);
    }

    public Cliente modificarCliente(Long id, String nombreCompleto, String email, String telefono, String notas) throws ClienteException {
        return sistemaStudio.modificarCliente(id, nombreCompleto, email, telefono, notas);
    }

    public void eliminarCliente(Long id) throws ClienteException {
        sistemaStudio.eliminarCliente(id);
    }

    public Material crearMaterial(String nombre, int stock, BigDecimal precioUnitario, String marca, Categoria categoria, int umbralMinimo) throws MaterialException {
        return sistemaStudio.crearMaterial(nombre, stock, precioUnitario, marca, categoria, umbralMinimo);
    }

    public Material modificarMaterial(long id,String nombre, int stock, BigDecimal precioUnitario, String marca, Categoria categoria, int umbralMinimo) throws MaterialException {
        return sistemaStudio.modificarMaterial(id, nombre, stock, precioUnitario, marca, categoria, umbralMinimo);
    }

    public void eliminarMaterial(Long id) throws MaterialException {
        sistemaStudio.eliminarMaterial(id);
    }

    public List<Material> listarMateriales() throws MaterialException {
        return sistemaStudio.listarMateriales();
    }

    public Servicio crearServicio(String nombre, List<Usuario> esteticistasHabilitadas, int tiempoEstimado, List<Material> materiales, BigDecimal precioBase) throws ServicioException {
        return sistemaStudio.crearServicio(nombre, esteticistasHabilitadas, tiempoEstimado, materiales, precioBase);
    }

    public Servicio modificarServicio(long id, String nombre, List<Usuario> esteticistasHabilitadas, int tiempoEstimado, List<Material> materiales, BigDecimal precioBase) throws ServicioException {
        return sistemaStudio.modificarServicio(id, nombre, esteticistasHabilitadas, tiempoEstimado, materiales, precioBase);
    }

    public void eliminarServicio(long id) throws ServicioException {
        sistemaStudio.eliminarServicio(id);
    }

    public List<Servicio> listarServicios() throws ServicioException {
        return sistemaStudio.listarServicios();
    }

    public void registrarPago(MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo, Long idTurno) throws PagoException {
        sistemaPago.registrarPago(idTurno, metodoPago, monto, fechaPago, tipo);
    }

    public Turno crearTurno(LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio, String nombreCliente, String mailCliente, String telefonoCliente, Integer duracionMin, BigDecimal precioFinal) throws TurnoException, ClienteException {
        return sistemaAgenda.crearTurno(fecha, hora, idEsteticista, idServicio, nombreCliente, mailCliente, telefonoCliente, duracionMin, precioFinal);
    }

    public List<Turno> listarTurnos(LocalDate desde, LocalDate hasta, Long idEsteticista, String nombreUsuarioLogueado) throws TurnoException {
        return sistemaAgenda.listarTurnos(desde, hasta, idEsteticista, nombreUsuarioLogueado);
    }

    public Turno modificarTurno(long id, LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio, Integer duracionMin) throws TurnoException {
        return sistemaAgenda.modificarTurno(id, fecha, hora, idEsteticista, idServicio, duracionMin);
    }

    public Turno cancelarTurno(long id, boolean devolverSenia) throws TurnoException {
        return sistemaAgenda.cancelarTurno(id, devolverSenia);
    }

    public Turno marcarNoAsistio(long id, DestinoSenia destinoSenia) throws TurnoException {
        return sistemaAgenda.marcarNoAsistio(id, destinoSenia);
    }

    public Pago modificarPago(Long id, MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo) throws PagoException {
       return sistemaPago.modificarPago(id, metodoPago, monto, fechaPago, tipo);
    }

    public BloqueoHorario crearBloqueo(Long idEsteticista, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo, String nombreUsuarioLogueado) throws TurnoException {
        return sistemaAgenda.crearBloqueo(idEsteticista, fecha, horaInicio, horaFin, motivo, nombreUsuarioLogueado);
    }

    public List<BloqueoHorario> listarBloqueos(LocalDate desde, LocalDate hasta, Long idEsteticista, String nombreUsuarioLogueado) throws TurnoException {
        return sistemaAgenda.listarBloqueos(desde, hasta, idEsteticista, nombreUsuarioLogueado);
    }

    public void eliminarBloqueo(long id, String nombreUsuarioLogueado) throws TurnoException {
        sistemaAgenda.eliminarBloqueo(id, nombreUsuarioLogueado);
    }
}
## src\main\java\com\kinastudio\webapp\dominio\excepciones\MaterialException.java <a id="MaterialException_java"></a>

package com.kinastudio.webapp.dominio.excepciones;

public class MaterialException extends Exception {
    public MaterialException(String mensaje) {
        super(mensaje);
    }
}

## src\main\java\com\kinastudio\webapp\dominio\Estado.java <a id="Estado_java"></a>

package com.kinastudio.webapp.dominio;

public enum Estado {
    SIN_CONFIRMAR,
    CONFIRMADO,
    REALIZADO,
    NO_ASISTIO,
    CANCELADO
}

## src\main\java\com\kinastudio\webapp\dominio\MetodoPago.java <a id="MetodoPago_java"></a>

package com.kinastudio.webapp.dominio;

public enum MetodoPago {
    MERCADOPAGO,
    TRANSFERENCIA,
    EFECTIVO,
    SALDO_A_FAVOR
}

## src\main\java\com\kinastudio\webapp\dominio\Notificacion.java <a id="Notificacion_java"></a>

### Dependencies

- `java.time.LocalDateTime`

package com.kinastudio.webapp.dominio;

import java.time.LocalDateTime;

public class Notificacion {
    private long id;
    private String mensaje;
    private String email;
    private LocalDateTime fechaHora;

    public Notificacion(long id, String mensaje, String email, LocalDateTime fechaHora){
        this.id = id;
        this.mensaje = mensaje;
        this.email = email;
        this.fechaHora = fechaHora;
    }
}

## src\main\java\com\kinastudio\webapp\dominio\Pago.java <a id="Pago_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDateTime`
- `jakarta.annotation.Generated`
- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.EnumType`
- `jakarta.persistence.Enumerated`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.JoinColumn`
- `jakarta.persistence.ManyToOne`
- `jakarta.persistence.Table`

package com.kinastudio.webapp.dominio;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false)
    private MetodoPago metodoPago;

    @Column (name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column (name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pago", nullable = false)
    private TipoPago tipo; //senia o saldo

    @Column (name = "propina", precision = 10, scale = 2)
    private BigDecimal propina;

    protected Pago() {
    }

    public Pago(MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo) {
        this.metodoPago = metodoPago;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.tipo = tipo;
    }

    public long getId() {
        return id;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public TipoPago getTipo() {
        return tipo;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public void setTipo(TipoPago tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getPropina() {
        return propina;
    }

    public void setPropina(BigDecimal propina) {
        this.propina = propina;
    }
}

## src\main\java\com\kinastudio\webapp\dominio\repositorios\MaterialRepository.java <a id="MaterialRepository_java"></a>

### Dependencies

- `java.util.ArrayList`
- `org.springframework.data.jpa.repository.JpaRepository`
- `com.kinastudio.webapp.dominio.Categoria`
- `com.kinastudio.webapp.dominio.Material`

package com.kinastudio.webapp.dominio.repositorios;

import java.util.ArrayList;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Categoria;
import com.kinastudio.webapp.dominio.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Material findByNombreIgnoreCase(String nombre);

    Material findByCategoria(Categoria categoria);

    boolean existsByNombreIgnoreCase(String nombre);

    ArrayList<Material> findByMarcaIgnoreCase(String marca);

    boolean existsByMarcaIgnoreCase(String marca);

    boolean existsByNombreIgnoreCaseAndMarcaIgnoreCase(String nombre, String marca);

    boolean existsByNombreIgnoreCaseAndMarcaIgnoreCaseAndIdNot(String nombre, String marca, Long id);
}
## src\main\java\com\kinastudio\webapp\presentadores\GlobalExceptionHandler.java <a id="GlobalExceptionHandler_java"></a>

### Dependencies

- `org.springframework.http.HttpStatus`
- `org.springframework.http.ResponseEntity`
- `org.springframework.web.bind.annotation.ExceptionHandler`
- `org.springframework.web.bind.annotation.RestControllerAdvice`
- `com.kinastudio.webapp.dominio.excepciones.ClienteException`
- `com.kinastudio.webapp.dominio.excepciones.MaterialException`
- `com.kinastudio.webapp.dominio.excepciones.PagoException`
- `com.kinastudio.webapp.dominio.excepciones.ServicioException`
- `com.kinastudio.webapp.dominio.excepciones.TurnoException`
- `com.kinastudio.webapp.dominio.excepciones.UsuarioException`

package com.kinastudio.webapp.presentadores;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.MaterialException;
import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.excepciones.ServicioException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.excepciones.UsuarioException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsuarioException.class)
    public ResponseEntity<String> handleUsuarioInvalidoException(UsuarioException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(ClienteException.class)
    public ResponseEntity<String> handleClienteInvalidoException(ClienteException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(MaterialException.class)
    public ResponseEntity<String> handleMaterialInvalidoException(MaterialException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(ServicioException.class)
    public ResponseEntity<String> handleServicioInvalidoException(ServicioException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(PagoException.class)
    public ResponseEntity<String> handlePagoInvalidoException(PagoException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(TurnoException.class)
    public ResponseEntity<String> handleTurnoInvalidoException(TurnoException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

}
## src\main\java\com\kinastudio\webapp\dtos\PagoDto.java <a id="PagoDto_java"></a>

### Dependencies

- `com.kinastudio.webapp.dominio.MetodoPago`
- `com.kinastudio.webapp.dominio.Pago`
- `com.kinastudio.webapp.dominio.TipoPago`

package com.kinastudio.webapp.dtos;

import com.kinastudio.webapp.dominio.MetodoPago;
import com.kinastudio.webapp.dominio.Pago;
import com.kinastudio.webapp.dominio.TipoPago;

public class PagoDto {
    public long id;
    public MetodoPago metodoPago;
    public String monto;
    public String fechaPago;
    public TipoPago tipo;

    public PagoDto(Pago pago) {
        this.id = pago.getId();
        this.metodoPago = pago.getMetodoPago();
        this.monto = pago.getMonto().toString();
        this.fechaPago = pago.getFechaPago().toString();
        this.tipo = pago.getTipo();
    }

}

## src\main\java\com\kinastudio\webapp\presentadores\PresentadorCliente.java <a id="PresentadorCliente_java"></a>

### Dependencies

- `java.util.ArrayList`
- `java.util.List`
- `org.springframework.web.bind.annotation.DeleteMapping`
- `org.springframework.web.bind.annotation.GetMapping`
- `org.springframework.web.bind.annotation.PathVariable`
- `org.springframework.web.bind.annotation.PostMapping`
- `org.springframework.web.bind.annotation.PutMapping`
- `org.springframework.web.bind.annotation.RequestMapping`
- `org.springframework.web.bind.annotation.RequestParam`
- `org.springframework.web.bind.annotation.RestController`
- `com.kinastudio.webapp.dominio.Cliente`
- `com.kinastudio.webapp.dominio.Fachada`
- `com.kinastudio.webapp.dominio.excepciones.ClienteException`
- `com.kinastudio.webapp.dtos.ClienteDto`

package com.kinastudio.webapp.presentadores;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.Cliente;
import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dtos.ClienteDto;

@RestController
@RequestMapping("/clientes")
public class PresentadorCliente {

    private Fachada fachada;

    public PresentadorCliente(Fachada fachada) {
        this.fachada = fachada;
    }

    @PostMapping("/crear")
    public Commands crearCliente(@RequestParam String nombreCompleto, @RequestParam(required = false) String email, @RequestParam String telefono, @RequestParam(required = false) String notas) throws ClienteException {
        Cliente nuevo = fachada.crearCliente(nombreCompleto, email, telefono, notas);
        return Commands.create(new Command("nuevoCliente", new ClienteDto(nuevo)));
    }

    @GetMapping
    public Commands listarClientes() throws ClienteException {
        List<ClienteDto> clientes = new ArrayList<>();
        for (Cliente cliente : fachada.listarClientes()) {
            clientes.add(new ClienteDto(cliente));
        }
        return Commands.create(new Command("clientes", clientes));
    }

    @GetMapping("/{id}")
    public Commands obtenerCliente(@PathVariable Long id) throws ClienteException {
        Cliente cliente = fachada.buscarCliente(id);
        return Commands.create(new Command("cliente", new ClienteDto(cliente)));
    }

    @PutMapping("/{id}")
    public Commands modificarCliente(@PathVariable Long id, @RequestParam String nombreCompleto, @RequestParam(required = false) String email, @RequestParam String telefono, @RequestParam(required = false) String notas) throws ClienteException {
        Cliente modificado = fachada.modificarCliente(id, nombreCompleto, email, telefono, notas);
        return Commands.create(new Command("cliente", new ClienteDto(modificado)));
    }

    @DeleteMapping("/{id}")
    public void eliminarCliente(@PathVariable Long id) throws ClienteException {
        fachada.eliminarCliente(id);
    }
}
## src\main\java\com\kinastudio\webapp\dominio\Servicio.java <a id="Servicio_java"></a>

### Dependencies

- `java.util.ArrayList`
- `java.util.List`
- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.Id`
- `jakarta.persistence.JoinColumn`
- `jakarta.persistence.JoinTable`
- `jakarta.persistence.ManyToMany`
- `jakarta.persistence.Table`
- `jakarta.persistence.GenerationType`
- `java.math.BigDecimal`

package com.kinastudio.webapp.dominio;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;

import java.math.BigDecimal;

@Entity
@Table(name = "servicio")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @ManyToMany
    @JoinTable(name = "servicio_esteticista", joinColumns = @JoinColumn(name = "servicio_id"), inverseJoinColumns = @JoinColumn(name = "esteticista_id"))
    private List<Usuario> esteticistasHabilitadas = new ArrayList<>();

    @Column(name = "tiempo_estimado", nullable = false)
    private int tiempoEstimado;

    @ManyToMany
    @JoinTable(name = "servicio_material", joinColumns = @JoinColumn(name = "servicio_id"), inverseJoinColumns = @JoinColumn(name = "material_id"))
    private List<Material> materiales = new ArrayList<>();

    @Column(name = "precio_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioBase;

    protected Servicio() {
    }

    public Servicio(String nombre, List<Usuario> esteticistasHabilitadas, int tiempoEstimado, List<Material> materiales, BigDecimal precioBase) {
        this.nombre = nombre;
        this.esteticistasHabilitadas = new ArrayList<>(esteticistasHabilitadas);
        this.tiempoEstimado = tiempoEstimado;
        this.materiales = new ArrayList<>(materiales);
        this.precioBase = precioBase;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Usuario> getEsteticistasHabilitadas() {
        return esteticistasHabilitadas;
    }

    public int getTiempoEstimado() {
        return tiempoEstimado;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public List<Material> getMateriales() {
        return materiales;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTiempoEstimado(int tiempoEstimado) {
        this.tiempoEstimado = tiempoEstimado;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public void setEsteticistasHabilitadas(List<Usuario> esteticistasHabilitadas) {
    this.esteticistasHabilitadas = new ArrayList<>(esteticistasHabilitadas);
}

    public void setMateriales(List<Material> materiales) {
        this.materiales = new ArrayList<>(materiales);
}
}
## src\main\java\com\kinastudio\webapp\config\SecurityConfig.java <a id="SecurityConfig_java"></a>

### Dependencies

- `org.springframework.context.annotation.Bean`
- `org.springframework.context.annotation.Configuration`
- `org.springframework.http.HttpMethod`
- `org.springframework.http.HttpStatus`
- `org.springframework.security.config.Customizer`
- `org.springframework.security.config.annotation.web.builders.HttpSecurity`
- `org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder`
- `org.springframework.security.crypto.password.PasswordEncoder`
- `org.springframework.security.web.SecurityFilterChain`
- `org.springframework.security.web.authentication.HttpStatusEntryPoint`

package com.kinastudio.webapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Seguridad de la API: un único login con usuario y contraseña (sesión con cookie).
 * 
 * - POST /acceso/login inicia sesión (campos: nombreUsuario y password)
 * - POST /acceso/logout cierra sesión
 * - GET /acceso/csrf entrega el token CSRF que el front envía en las peticiones que modifican datos
 * - GET /acceso/yo devuelve el usuario con sesión iniciada
 * 
 * Permisos:
 * - Sin sesión solo se puede usar el login, el token CSRF y la recuperación de contraseña.
 * - Solo el administrador puede registrar esteticistas, gestionar clientes (/clientes/**)
 * y gestionar materiales (/studio/**).
 * - El resto de los endpoints pide sesión iniciada, con cualquier rol.
 * 
 * La protección CSRF está activa (es el comportamiento por defecto de Spring Security).
 * /
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error", "/acceso/csrf", "/acceso/recuperarPassword", "/acceso/restablecerPassword").permitAll()
                .requestMatchers("/acceso/registroEsteticista").hasRole("ADMINISTRADOR")
                .requestMatchers("/clientes", "/clientes/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/studio", "/studio/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/pagos", "/pagos/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/agenda/bloqueos", "/agenda/bloqueos/**").authenticated()
                .requestMatchers("/agenda/turnos/crear").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/agenda/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/agenda/**").hasRole("ADMINISTRADOR")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginProcessingUrl("/acceso/login")
                .usernameParameter("nombreUsuario")
                .passwordParameter("password")
                .successHandler((request, response, authentication) ->
                    response.setStatus(HttpStatus.OK.value()))
                .failureHandler((request, response, exception) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType("text/plain;charset=UTF-8");
                    response.getWriter().write("Usuario o contraseña incorrectos.");
                })
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/acceso/logout")
                .logoutSuccessHandler((request, response, authentication) ->
                    response.setStatus(HttpStatus.OK.value())))
            // Sin sesión se responde 401 en lugar de redirigir a una página de login
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
## src\main\java\com\kinastudio\webapp\presentadores\PresentadorAgenda.java <a id="PresentadorAgenda_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDate`
- `java.time.LocalTime`
- `java.util.List`
- `org.springframework.format.annotation.DateTimeFormat`
- `org.springframework.security.core.Authentication`
- `org.springframework.web.bind.annotation.DeleteMapping`
- `org.springframework.web.bind.annotation.GetMapping`
- `org.springframework.web.bind.annotation.PathVariable`
- `org.springframework.web.bind.annotation.PostMapping`
- `org.springframework.web.bind.annotation.PutMapping`
- `org.springframework.web.bind.annotation.RequestMapping`
- `org.springframework.web.bind.annotation.RequestParam`
- `org.springframework.web.bind.annotation.RestController`
- `com.kinastudio.webapp.dominio.BloqueoHorario`
- `com.kinastudio.webapp.dominio.DestinoSenia`
- `com.kinastudio.webapp.dominio.Fachada`
- `com.kinastudio.webapp.dominio.Turno`
- `com.kinastudio.webapp.dominio.excepciones.ClienteException`
- `com.kinastudio.webapp.dominio.excepciones.TurnoException`
- `com.kinastudio.webapp.dtos.BloqueoHorarioDto`
- `com.kinastudio.webapp.dtos.TurnoDto`

package com.kinastudio.webapp.presentadores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.BloqueoHorario;
import com.kinastudio.webapp.dominio.DestinoSenia;
import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.Turno;
import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dtos.BloqueoHorarioDto;
import com.kinastudio.webapp.dtos.TurnoDto;

@RestController
@RequestMapping("/agenda")
public class PresentadorAgenda {

    private Fachada fachada;

    public PresentadorAgenda(Fachada fachada) {
        this.fachada = fachada;
    }

    @PostMapping("/turnos/crear")
    public Commands crearTurno(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora, @RequestParam Long idEsteticista,
        @RequestParam long idServicio, @RequestParam String telefonoCliente, @RequestParam(required = false) String nombreCliente, @RequestParam(required = false) String mailCliente,
        @RequestParam(required = false) Integer duracionMin, @RequestParam(required = false) BigDecimal precioFinal) throws TurnoException, ClienteException {
        Turno nuevo = fachada.crearTurno(fecha, hora, idEsteticista, idServicio, nombreCliente, mailCliente, telefonoCliente, duracionMin, precioFinal);
        return Commands.create(new Command("nuevoTurno", new TurnoDto(nuevo)));
    }

    @GetMapping("/turnos")
    public Commands listarTurnos(Authentication auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(required = false) Long idEsteticista) throws TurnoException {
        List<TurnoDto> turnos = fachada.listarTurnos(desde, hasta, idEsteticista, auth.getName()).stream().map(TurnoDto::new).toList();
        return Commands.create(new Command("listarTurnos", turnos));
    }

    @PutMapping("/turnos/{id}")
    public Commands modificarTurno(@PathVariable long id, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
        @RequestParam Long idEsteticista, @RequestParam long idServicio,
        @RequestParam(required = false) Integer duracionMin) throws TurnoException {
        Turno turno = fachada.modificarTurno(id, fecha, hora, idEsteticista, idServicio, duracionMin);
        return Commands.create(new Command("modificarTurno", new TurnoDto(turno)));
    }

    @PutMapping("/turnos/{id}/cancelar")
    public Commands cancelarTurno(@PathVariable long id, @RequestParam(defaultValue = "false") boolean devolverSenia) throws TurnoException {
        Turno turno = fachada.cancelarTurno(id, devolverSenia);
        return Commands.create(new Command("cancelarTurno", new TurnoDto(turno)));
    }

    @PutMapping("/turnos/{id}/noasistio")
    public Commands marcarNoAsistio(@PathVariable long id, @RequestParam(required = false) DestinoSenia destinoSenia) throws TurnoException {
        Turno turno = fachada.marcarNoAsistio(id, destinoSenia);
        return Commands.create(new Command("noAsistio", new TurnoDto(turno)));
    }

    @PostMapping("/bloqueos/crear")
    public Commands crearBloqueo(Authentication auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
        @RequestParam(required = false) Long idEsteticista, @RequestParam(required = false) String motivo) throws TurnoException {
        BloqueoHorario nuevo = fachada.crearBloqueo(idEsteticista, fecha, horaInicio, horaFin, motivo, auth.getName());
        return Commands.create(new Command("nuevoBloqueo", new BloqueoHorarioDto(nuevo)));
    }

    @GetMapping("/bloqueos")
    public Commands listarBloqueos(Authentication auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(required = false) Long idEsteticista) throws TurnoException {
        List<BloqueoHorarioDto> bloqueos = fachada.listarBloqueos(desde, hasta, idEsteticista, auth.getName()).stream().map(BloqueoHorarioDto::new).toList();
        return Commands.create(new Command("listarBloqueos", bloqueos));
    }

    @DeleteMapping("/bloqueos/{id}")
    public Commands eliminarBloqueo(Authentication auth, @PathVariable long id) throws TurnoException {
        fachada.eliminarBloqueo(id, auth.getName());
        return Commands.create(new Command("eliminarBloqueo", id));
    }
}
## src\main\java\com\kinastudio\webapp\dominio\repositorios\PagoRepository.java <a id="PagoRepository_java"></a>

### Dependencies

- `org.springframework.data.jpa.repository.JpaRepository`
- `com.kinastudio.webapp.dominio.Pago`

package com.kinastudio.webapp.dominio.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {

}

## src\main\java\com\kinastudio\webapp\presentadores\PresentadorStudio.java <a id="PresentadorStudio_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.util.List`
- `org.springframework.web.bind.annotation.PostMapping`
- `org.springframework.web.bind.annotation.RequestMapping`
- `org.springframework.web.bind.annotation.RequestParam`
- `org.springframework.web.bind.annotation.RestController`
- `com.kinastudio.webapp.dominio.Categoria`
- `com.kinastudio.webapp.dominio.Fachada`
- `com.kinastudio.webapp.dominio.Material`
- `com.kinastudio.webapp.dominio.Servicio`
- `com.kinastudio.webapp.dominio.Usuario`
- `com.kinastudio.webapp.dominio.excepciones.MaterialException`
- `com.kinastudio.webapp.dominio.excepciones.ServicioException`
- `com.kinastudio.webapp.dominio.excepciones.UsuarioException`
- `com.kinastudio.webapp.dtos.MaterialDto`
- `com.kinastudio.webapp.dtos.ServicioDto`
- `com.kinastudio.webapp.dtos.UsuarioDto`
- `org.springframework.web.bind.annotation.PutMapping`
- `org.springframework.web.bind.annotation.DeleteMapping`
- `org.springframework.web.bind.annotation.GetMapping`
- `org.springframework.web.bind.annotation.PathVariable`

package com.kinastudio.webapp.presentadores;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.Categoria;
import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.Material;
import com.kinastudio.webapp.dominio.Servicio;
import com.kinastudio.webapp.dominio.Usuario;
import com.kinastudio.webapp.dominio.excepciones.MaterialException;
import com.kinastudio.webapp.dominio.excepciones.ServicioException;
import com.kinastudio.webapp.dominio.excepciones.UsuarioException;
import com.kinastudio.webapp.dtos.MaterialDto;
import com.kinastudio.webapp.dtos.ServicioDto;
import com.kinastudio.webapp.dtos.UsuarioDto;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/studio")
public class PresentadorStudio {
    private Fachada fachada;

    public PresentadorStudio(Fachada fachada) {
        this.fachada = fachada;
    }

    //materiales

    @GetMapping("/vistaConectada")
    public Commands vistaConectada() throws MaterialException, UsuarioException {
        return Commands.create(materiales(), esteticistas());
    }

    @GetMapping("/materiales")
    public Commands listarMateriales() throws MaterialException {
        return Commands.create(new Command("listarMateriales", fachada.listarMateriales().stream().map(MaterialDto::new).collect(java.util.stream.Collectors.toList())));
    }

    @PostMapping("/materiales/crear")
    public Commands crearMaterial(@RequestParam String nombre, @RequestParam int stock, @RequestParam BigDecimal precioUnitario, @RequestParam String marca, @RequestParam Categoria categoria, @RequestParam int umbralMinimo) throws MaterialException {
        Material nuevo = fachada.crearMaterial(nombre, stock, precioUnitario, marca, categoria, umbralMinimo);
        return Commands.create(new Command("nuevoMaterial", new MaterialDto(nuevo)));
    }

    @PutMapping("/materiales/{id}")
    public Commands modificarMaterial(@PathVariable long id, @RequestParam String nombre, @RequestParam int stock, @RequestParam BigDecimal precioUnitario, @RequestParam String marca, @RequestParam Categoria categoria, @RequestParam int umbralMinimo) throws MaterialException {
        Material entity = fachada.modificarMaterial(id, nombre, stock, precioUnitario, marca, categoria, umbralMinimo);
        return Commands.create(new Command("modificarMaterial", new MaterialDto(entity)));
    }

    @DeleteMapping("/materiales/{id}")
    public Commands eliminarMaterial(@PathVariable long id) throws MaterialException {
        fachada.eliminarMaterial(id);
        return Commands.create(new Command("eliminarMaterial", id));
    }

    //servicios

    @PostMapping("/servicios/crear")
    public Commands crearServicio(@RequestParam String nombre, @RequestParam List<Usuario> esteticistasHabilitadas, @RequestParam int tiempoEstimado, @RequestParam List<Material> materiales, @RequestParam BigDecimal precioBase) throws ServicioException {
        fachada.crearServicio(nombre, esteticistasHabilitadas, tiempoEstimado, materiales, precioBase);
        return Commands.create(new Command("servicioCreado", null));
    }

    private Command materiales() throws MaterialException {
        List<Material> materiales = fachada.listarMateriales();
        return new Command("materiales", materiales.stream().map(MaterialDto::new).toList());
    }

    private Command esteticistas() throws UsuarioException {
        List<Usuario> esteticistas = fachada.listarEsteticistas();
        return new Command("esteticistas", esteticistas.stream().map(UsuarioDto::new).toList());
    }

    @PutMapping("/servicios/{id}")
    public Commands modificarServicio(@PathVariable long id, @RequestParam String nombre, @RequestParam List<Usuario> esteticistasHabilitadas, @RequestParam int tiempoEstimado, @RequestParam List<Material> materiales, @RequestParam BigDecimal precioBase) throws ServicioException {
        Servicio servicio = fachada.modificarServicio(id, nombre, esteticistasHabilitadas, tiempoEstimado, materiales, precioBase);
        return Commands.create(new Command("modificarServicio", new ServicioDto(servicio)));
    }

    @DeleteMapping("/servicios/{id}")
    public Commands eliminarServicio(@PathVariable long id) throws ServicioException {
        fachada.eliminarServicio(id);
        return Commands.create(new Command("eliminarServicio", id));
    }

    @GetMapping("/servicios")
    public Commands listarServicios() throws ServicioException {
        return Commands.create(new Command("listarServicios", fachada.listarServicios().stream().map(ServicioDto::new).collect(java.util.stream.Collectors.toList())));
    }
}
## src\main\java\com\kinastudio\webapp\presentadores\PresentadorPago.java <a id="PresentadorPago_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDateTime`
- `org.springframework.format.annotation.DateTimeFormat`
- `org.springframework.web.bind.annotation.PathVariable`
- `org.springframework.web.bind.annotation.PostMapping`
- `org.springframework.web.bind.annotation.PutMapping`
- `org.springframework.web.bind.annotation.RequestMapping`
- `org.springframework.web.bind.annotation.RequestParam`
- `org.springframework.web.bind.annotation.RestController`
- `com.kinastudio.webapp.dominio.Pago`
- `com.kinastudio.webapp.dominio.Fachada`
- `com.kinastudio.webapp.dominio.MetodoPago`
- `com.kinastudio.webapp.dominio.TipoPago`
- `com.kinastudio.webapp.dominio.excepciones.PagoException`
- `com.kinastudio.webapp.dtos.PagoDto`

package com.kinastudio.webapp.presentadores;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.Pago;
import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.MetodoPago;
import com.kinastudio.webapp.dominio.TipoPago;
import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dtos.PagoDto;

@RestController
@RequestMapping("/pagos")
public class PresentadorPago {
    private Fachada fachada;

    public PresentadorPago(Fachada fachada) {
        this.fachada = fachada;
    }

    @PostMapping("/registrarPago")
    public Commands registrarPago(@RequestParam MetodoPago metodoPago, @RequestParam BigDecimal monto,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaPago, @RequestParam TipoPago tipo, @RequestParam Long idTurno) throws PagoException {
        fachada.registrarPago( metodoPago, monto, fechaPago, tipo, idTurno);
        return Commands.create(new Command("pagoRegistrado", "El pago ha sido registrado exitosamente."));
    }

     @PutMapping("/{id}")
    public PagoDto modificarPago(@PathVariable Long id, @RequestParam MetodoPago metodoPago, @RequestParam BigDecimal monto, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaPago, @RequestParam TipoPago tipo) throws PagoException {
        Pago modificado = fachada.modificarPago(id, metodoPago, monto, fechaPago, tipo);
        return new PagoDto(modificado);
    }

}

## src\main\java\com\kinastudio\webapp\presentadores\PresentadorAcceso.java <a id="PresentadorAcceso_java"></a>

### Dependencies

- `java.util.Map`
- `org.springframework.security.core.Authentication`
- `org.springframework.security.core.GrantedAuthority`
- `org.springframework.security.web.csrf.CsrfToken`
- `org.springframework.web.bind.annotation.GetMapping`
- `org.springframework.web.bind.annotation.PostMapping`
- `org.springframework.web.bind.annotation.RequestMapping`
- `org.springframework.web.bind.annotation.RequestParam`
- `org.springframework.web.bind.annotation.RestController`
- `com.kinastudio.webapp.dominio.Fachada`
- `com.kinastudio.webapp.dominio.Usuario`
- `com.kinastudio.webapp.dominio.excepciones.UsuarioException`
- `com.kinastudio.webapp.dtos.UsuarioDto`

package com.kinastudio.webapp.presentadores;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.Usuario;
import com.kinastudio.webapp.dominio.excepciones.UsuarioException;
import com.kinastudio.webapp.dtos.UsuarioDto;


/**
 * Endpoints de apoyo al login. No tocan el dominio: la sesión la maneja Spring Security.
 */
@RestController
@RequestMapping("/acceso")
public class PresentadorAcceso {

    private Fachada fachada;

    public PresentadorAcceso(Fachada fachada){
        this.fachada = fachada;
    }

    /** Token que el front manda en el header indicado en las peticiones POST, PUT y DELETE. */
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }

    /** Usuario con sesión iniciada. Sin sesión responde 401. */
    @GetMapping("/yo")
    public Map<String, String> yo(Authentication authentication) {
        String rol = authentication.getAuthorities().stream()
            .findFirst()
            .map(GrantedAuthority::getAuthority)
            .orElse("")
            .replace("ROLE_", "");
        return Map.of("nombreUsuario", authentication.getName(), "rol", rol);
    }

     @GetMapping("/perfil")
    public UsuarioDto perfil(Authentication auth) throws UsuarioException {
        return new UsuarioDto(fachada.obtenerUsuario(auth.getName()));
    }

    @PostMapping("/perfil")
    public Commands modificarPerfil(Authentication auth, @RequestParam String email, @RequestParam String nombreCompleto, @RequestParam(required = false) String comentario) throws UsuarioException{
        Usuario usuario = fachada.modificarUsuario(auth.getName(), email, nombreCompleto, comentario);
        return Commands.create(new Command("usuario modificado.", new UsuarioDto(usuario)));
    }

    @PostMapping("/cambiarPassword")
    public Commands modificarPassword(Authentication authentication, @RequestParam String passwordActual, @RequestParam String passwordNueva) throws UsuarioException{
        fachada.cambiarPassword(authentication.getName(), passwordActual, passwordNueva);
        return Commands.create(mensaje("Contraseña modificada con éxito."));
    }

    @PostMapping("/recuperarPassword")
    public Commands recuperarPassword(@RequestParam String email) throws UsuarioException{
        fachada.solicitarRecuperacionPassword(email);
        return Commands.create(mensaje("Si el mail está registrado, te enviamos un enlace para restablecer tu contraseña."));
    }

    @PostMapping("/restablecerPassword")
    public Commands restablecerPassword(@RequestParam String token, @RequestParam String passwordNueva) throws UsuarioException{
        fachada.restablecerPassword(token, passwordNueva);
        return Commands.create(mensaje("Contraseña restablecida con éxito."));
    }

    @PostMapping("/registroEsteticista")
    public Commands registrarEsteticista(@RequestParam String email, @RequestParam String nombreUsuario, @RequestParam String password, @RequestParam String nombreCompleto)
     throws UsuarioException {
        Usuario usuarioNuevo = fachada.registrarEsteticista(email, nombreUsuario, password, nombreCompleto);
        return Commands.create(crearEsteticista(usuarioNuevo));
    }

    private Command crearEsteticista(Usuario usuario){
        return new Command("nuevoUsuario", new UsuarioDto(usuario));
    }

    private Command mensaje(String mensaje){
        return new Command("idMensaje", mensaje);
    }
}
## src\main\java\com\kinastudio\webapp\dominio\excepciones\PagoException.java <a id="PagoException_java"></a>

package com.kinastudio.webapp.dominio.excepciones;

public class PagoException extends Exception {
    public PagoException(String message) {
        super(message);
    }
}

## src\main\java\com\kinastudio\webapp\dtos\ServicioDto.java <a id="ServicioDto_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.util.List`
- `com.kinastudio.webapp.dominio.Servicio`

package com.kinastudio.webapp.dtos;

import java.math.BigDecimal;
import java.util.List;

import com.kinastudio.webapp.dominio.Servicio;

public record ServicioDto(
        long id,
        String nombre,
        int tiempoEstimado,
        BigDecimal precioBase,
        List<UsuarioDto> esteticistasHabilitadas,
        List<MaterialDto> materiales) {

    public ServicioDto(Servicio servicio) {
        this(servicio.getId(),
                servicio.getNombre(),
                servicio.getTiempoEstimado(),
                servicio.getPrecioBase(),
                servicio.getEsteticistasHabilitadas().stream().map(UsuarioDto::new).toList(),
                servicio.getMateriales().stream().map(MaterialDto::new).toList());
    }


    public String getNombre() {
        return nombre;
    }

    public int getTiempoEstimado() {
        return tiempoEstimado;
    }


    }

## src\main\java\com\kinastudio\webapp\dominio\ServicioEmail.java <a id="ServicioEmail_java"></a>

package com.kinastudio.webapp.dominio;

public interface ServicioEmail {
    void enviarRecuperacion(String destinatario, String nombreCompleto, String token);
}
## src\main\java\com\kinastudio\webapp\dominio\ServicioEmailSmtp.java <a id="ServicioEmailSmtp_java"></a>

### Dependencies

- `org.slf4j.Logger`
- `org.slf4j.LoggerFactory`
- `org.springframework.beans.factory.ObjectProvider`
- `org.springframework.beans.factory.annotation.Value`
- `org.springframework.mail.MailException`
- `org.springframework.mail.SimpleMailMessage`
- `org.springframework.mail.javamail.JavaMailSender`
- `org.springframework.stereotype.Component`

package com.kinastudio.webapp.dominio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Envía los mails por SMTP (Brevo). Si no hay usuario SMTP configurado (KINA_MAIL_USER vacía),
 * escribe el enlace en el log para poder probar el flujo en desarrollo sin mandar mails.
 * /
@Component
public class ServicioEmailSmtp implements ServicioEmail {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioEmailSmtp.class);
    private static final String ASUNTO = "Kina Studio - Restablecer contraseña";

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String remitente;
    private final String urlFront;
    private final String usuarioSmtp;

    public ServicioEmailSmtp(ObjectProvider<JavaMailSender> mailSender,
            @Value("${kina.mail.remitente:}") String remitente,
            @Value("${kina.front.url:http://localhost:5173}") String urlFront,
            @Value("${spring.mail.username:}") String usuarioSmtp) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.urlFront = quitarBarrasFinales(urlFront);
        this.usuarioSmtp = usuarioSmtp;
    }

    @Override
    public void enviarRecuperacion(String destinatario, String nombreCompleto, String token) {
        String enlace = this.urlFront + "/?token=" + token;
        JavaMailSender sender = this.mailSender.getIfAvailable();

        if (sender == null || this.usuarioSmtp.isBlank()) {
            LOG.warn("SMTP sin configurar: no se envió el mail. Enlace de recuperación para {}: {}",
                    destinatario, enlace);
            return;
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        if (!this.remitente.isBlank()) {
            mensaje.setFrom(this.remitente);
        }
        mensaje.setTo(destinatario);
        mensaje.setSubject(ASUNTO);
        mensaje.setText("Hola " + nombreCompleto + ",\n\n"
                + "Recibimos un pedido para restablecer la contraseña de tu cuenta de Kina Studio.\n"
                + "Para elegir una contraseña nueva ingresá al siguiente enlace (vale 30 minutos):\n\n"
                + enlace + "\n\n"
                + "Si no fuiste vos, ignorá este mensaje: tu contraseña no se modifica.");
        try {
            sender.send(mensaje);
        } catch (MailException e) {
            LOG.error("No se pudo enviar el mail de recuperación a {}: {}", destinatario, e.getMessage());
        }
    }

    private static String quitarBarrasFinales(String url) {
        String limpia = url;
        while (limpia.endsWith("/")) {
            limpia = limpia.substring(0, limpia.length() - 1);
        }
        return limpia;
    }
}
## src\main\java\com\kinastudio\webapp\dominio\SistemaAcceso.java <a id="SistemaAcceso_java"></a>

### Dependencies

- `java.nio.charset.StandardCharsets`
- `java.security.MessageDigest`
- `java.security.NoSuchAlgorithmException`
- `java.security.SecureRandom`
- `java.time.LocalDateTime`
- `java.util.ArrayList`
- `java.util.Base64`
- `java.util.HexFormat`
- `java.util.List`
- `org.springframework.dao.DataIntegrityViolationException`
- `org.springframework.security.crypto.password.PasswordEncoder`
- `org.springframework.stereotype.Service`
- `org.springframework.transaction.annotation.Transactional`
- `com.kinastudio.webapp.dominio.excepciones.UsuarioException`
- `com.kinastudio.webapp.dominio.repositorios.TokenRecuperacionRepository`
- `com.kinastudio.webapp.dominio.repositorios.UsuarioRepository`

package com.kinastudio.webapp.dominio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kinastudio.webapp.dominio.excepciones.UsuarioException;
import com.kinastudio.webapp.dominio.repositorios.TokenRecuperacionRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

@Service
public class SistemaAcceso {

    //Coinciden con el largo de las columnas de la tabla usuarios
    private static final int MAX_EMAIL = 254;
    private static final int MAX_NOMBRE_USUARIO = 50;
    private static final int MAX_NOMBRE_COMPLETO = 100;
    //BCrypt solo usa los primeros 72 bytes de la contraseña
    private static final int MAX_PASSWORD_BYTES = 72;
    //Recuperación de contraseña
    private static final int MINUTOS_VIGENCIA_TOKEN = 30;
    private static final int BYTES_TOKEN = 32;
    private static final String ENLACE_INVALIDO = "El enlace no es válido o expiró.";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServicioEmail servicioEmail;

    public SistemaAcceso(UsuarioRepository usuarioRepository, TokenRecuperacionRepository tokenRepository,
            PasswordEncoder passwordEncoder, ServicioEmail servicioEmail) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.servicioEmail = servicioEmail;
    }

    public Usuario crearUsuario(String email, String nombreUsuario, String password, String nombreCompleto,
            TipoUsuario rol) throws UsuarioException {
        if (esVacio(nombreUsuario) || esVacio(password)) {
            throw new UsuarioException("Usuario y contraseña son obligatorios.");
        }
        if (!ValidadorEmail.esValido(email)) {
            throw new UsuarioException("El mail no es válido.");
        }
        if (esVacio(nombreCompleto)) {
            throw new UsuarioException("El nombre completo es obligatorio.");
        }
        if (rol == null) {
            throw new UsuarioException("El rol es obligatorio.");
        }
        validarLargos(email, nombreUsuario, password, nombreCompleto);
        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(nombreUsuario)) {
            throw new UsuarioException("Ese nombre de usuario no está disponible.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new UsuarioException("Ese mail ya está registrado.");
        }
        Usuario nuevo = new Usuario(email, nombreUsuario, passwordEncoder.encode(password), nombreCompleto, rol);
        try {
            return usuarioRepository.save(nuevo);
        } catch (DataIntegrityViolationException e) {
            // Dos altas simultáneas con el mismo dato: la base lo frena con sus restricciones únicas
            throw new UsuarioException("Ese mail o nombre de usuario ya está registrado.");
        }
    }

    public List<Usuario> listarEsteticistas() throws UsuarioException {
        return usuarioRepository.findAll();
    }

    public Usuario modificarUsuario(String nombreUsuario, String email, String nombreCompleto, String comentario) throws UsuarioException{
        Usuario usuario = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if (usuario == null) {
            throw new UsuarioException("Usuario no encontrado.");
        }
        if(!ValidadorEmail.esValido(email)){
            throw new UsuarioException("El mail no es válido.");
        }
        if(esVacio(nombreCompleto)){
            throw new UsuarioException("El nombre es obligatorio");
        }
         if (email.length() > MAX_EMAIL || nombreCompleto.length() > MAX_NOMBRE_COMPLETO){
            throw new UsuarioException("Algún dato supera el largo permitido.");
        }
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, usuario.getId())){
            throw new UsuarioException("Ese mail ya está registrado.");
        }
        usuario.setEmail(email);
        usuario.setNombreCompleto(nombreCompleto);
        usuario.setComentario(comentario);
        try{
            return usuarioRepository.save(usuario);
        }catch(DataIntegrityViolationException e){
            throw new UsuarioException("Ese mail ya está registrado");
        }
    }

    public Usuario obtenerUsuario(String nombreUsuario) throws UsuarioException {
        Usuario usuario = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if (usuario == null) {
            throw new UsuarioException("Usuario no encontrado.");
        }
        return usuario;
    }

    public void cambiarPassword(String nombreUsuario, String passwordActual, String nuevaPassword) throws UsuarioException{
        if(esVacio(nuevaPassword)||esVacio(passwordActual)){
            throw new UsuarioException("Debe completar la contraseña actual y la nueva.");
        }
        if(nuevaPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES){
            throw new UsuarioException("La contraseña es demasiado larga.");
        }
        Usuario usuario = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if(usuario == null){
            throw new UsuarioException("Usuario no encontrado.");
        }
        if (!passwordEncoder.matches(passwordActual, usuario.getPasswordHash())) {
            throw new UsuarioException("La contraseña actual es incorrecta.");
        }
        if (passwordEncoder.matches(nuevaPassword, usuario.getPasswordHash())) {
            throw new UsuarioException("La contraseña nueva debe ser distinta a la actual.");
        }
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);
    }

    /**
 * Paso 1 de la recuperación: si el mail pertenece a un usuario, le manda un enlace con un token.
 * Si no existe NO falla ni avisa: así nadie puede averiguar qué mails están registrados.
 * /
    public void solicitarRecuperacionPassword(String email) throws UsuarioException {
        if (esVacio(email)) {
            throw new UsuarioException("Debe ingresar el mail.");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email.trim());
        if (usuario == null) {
            return;
        }
        invalidarTokensPendientes(usuario);

        String token = generarToken();
        tokenRepository.save(new TokenRecuperacion(usuario, hashear(token),
                LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA_TOKEN)));
        servicioEmail.enviarRecuperacion(usuario.getEmail(), usuario.getNombreCompleto(), token);
    }

    /** Paso 2 de la recuperación: con el token del mail se elige la contraseña nueva. */
    @Transactional
    public void restablecerPassword(String token, String passwordNueva) throws UsuarioException {
        if (esVacio(passwordNueva)) {
            throw new UsuarioException("Debe completar la contraseña nueva.");
        }
        if (passwordNueva.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new UsuarioException("La contraseña es demasiado larga.");
        }
        if (esVacio(token)) {
            throw new UsuarioException(ENLACE_INVALIDO);
        }
        TokenRecuperacion registro = tokenRepository.findByTokenHash(hashear(token));
        if (registro == null || !registro.estaVigente(LocalDateTime.now())) {
            throw new UsuarioException(ENLACE_INVALIDO);
        }
        Usuario usuario = registro.getUsuario();
        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuarioRepository.save(usuario);
        // Marca este y cualquier otro enlace pendiente como usado
        invalidarTokensPendientes(usuario);
    }

    private void invalidarTokensPendientes(Usuario usuario) {
        var pendientes = tokenRepository.findByUsuarioAndUsadoFalse(usuario);
        pendientes.forEach(TokenRecuperacion::marcarUsado);
        tokenRepository.saveAll(pendientes);
    }

    private String generarToken() {
        byte[] bytes = new byte[BYTES_TOKEN];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashear(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 es obligatorio en toda JVM; no puede pasar
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private void validarLargos(String email, String nombreUsuario, String password, String nombreCompleto)
            throws UsuarioException {
        if (email.length() > MAX_EMAIL) {
            throw new UsuarioException("El mail no puede superar los " + MAX_EMAIL + " caracteres.");
        }
        if (nombreUsuario.length() > MAX_NOMBRE_USUARIO) {
            throw new UsuarioException(
                    "El nombre de usuario no puede superar los " + MAX_NOMBRE_USUARIO + " caracteres.");
        }
        if (nombreCompleto.length() > MAX_NOMBRE_COMPLETO) {
            throw new UsuarioException(
                    "El nombre completo no puede superar los " + MAX_NOMBRE_COMPLETO + " caracteres.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new UsuarioException("La contraseña es demasiado larga.");
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

}
## src\main\java\com\kinastudio\webapp\dominio\excepciones\ServicioException.java <a id="ServicioException_java"></a>

package com.kinastudio.webapp.dominio.excepciones;

public class ServicioException extends Exception{
    public ServicioException(String mensaje){
        super(mensaje);
    }
}
## src\main\java\com\kinastudio\webapp\dominio\Telefonos.java <a id="Telefonos_java"></a>

### Dependencies

- `com.kinastudio.webapp.dominio.excepciones.ClienteException`

package com.kinastudio.webapp.dominio;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;

public final class Telefonos {

    private static final String PREFIJO_URUGUAY = "598";
    // Un número uruguayo sin el 0 inicial ni el prefijo tiene 8 dígitos
    private static final int LARGO_NACIONAL = 8;
    // Largo mínimo de un número que ya trae su código de país (los hay más cortos solo dentro de un país)
    private static final int LARGO_MINIMO_CON_CODIGO = 10;
    private static final int LARGO_MINIMO_INTERNACIONAL = 8;
    private static final int LARGO_MAXIMO_INTERNACIONAL = 15;
    private static final String TELEFONO_INVALIDO = "El teléfono no es válido.";

    private Telefonos() {
    }

    /**
     * Devuelve el teléfono como "598" + 8 dígitos, sin espacios, guiones ni "+".
     * 099 123 456, +598 99 123 456 y 00598 99123456 dan todos 59899123456.
     * Un número de otro país se guarda solo con dígitos, con su código de país.
     * Normalizar un número ya normalizado devuelve el mismo número.
     */
    public static String normalizar(String telefono) throws ClienteException {
        if (telefono == null || telefono.isBlank()) {
            throw new ClienteException("El teléfono es obligatorio.");
        }
        String original = telefono.trim();
        String digitos = soloDigitos(original);

        boolean conCodigoDePais = original.startsWith("+");
        if (digitos.startsWith("00")) {
            digitos = digitos.substring(2);
            conCodigoDePais = true;
        }
        if (conCodigoDePais) {
            return normalizarConCodigoDePais(digitos);
        }

        if (digitos.startsWith("0")) {
            digitos = digitos.substring(1);
        }
        if (digitos.length() == LARGO_NACIONAL) {
            return PREFIJO_URUGUAY + digitos;
        }
        // Sin "+" ni "00" solo se acepta un número que ya trae su código de país; así el resultado
        // de normalizar (por ejemplo uno de otro país) se puede volver a normalizar sin error
        if (digitos.length() >= LARGO_MINIMO_CON_CODIGO) {
            return normalizarConCodigoDePais(digitos);
        }
        throw new ClienteException(TELEFONO_INVALIDO);
    }

    private static String normalizarConCodigoDePais(String digitos) throws ClienteException {
        if (digitos.startsWith(PREFIJO_URUGUAY)) {
            if (digitos.length() != PREFIJO_URUGUAY.length() + LARGO_NACIONAL) {
                throw new ClienteException(TELEFONO_INVALIDO);
            }
            return digitos;
        }
        if (digitos.length() < LARGO_MINIMO_INTERNACIONAL || digitos.length() > LARGO_MAXIMO_INTERNACIONAL) {
            throw new ClienteException(TELEFONO_INVALIDO);
        }
        return digitos;
    }

    private static String soloDigitos(String texto) {
        StringBuilder digitos = new StringBuilder();
        for (char c : texto.toCharArray()) {
            if (c >= '0' && c <= '9') {
                digitos.append(c);
            }
        }
        return digitos.toString();
    }
}
## src\main\java\com\kinastudio\webapp\dominio\SistemaStudio.java <a id="SistemaStudio_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.util.List`
- `org.springframework.dao.DataIntegrityViolationException`
- `org.springframework.stereotype.Service`
- `com.kinastudio.webapp.dominio.excepciones.ClienteException`
- `com.kinastudio.webapp.dominio.excepciones.MaterialException`
- `com.kinastudio.webapp.dominio.excepciones.ServicioException`
- `com.kinastudio.webapp.dominio.repositorios.ClienteRepository`
- `com.kinastudio.webapp.dominio.repositorios.MaterialRepository`
- `com.kinastudio.webapp.dominio.repositorios.ServicioRepository`
- `com.kinastudio.webapp.dominio.repositorios.TurnoRepository`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.MaterialException;
import com.kinastudio.webapp.dominio.excepciones.ServicioException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.MaterialRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;

@Service
public class SistemaStudio {

    private static final String TELEFONO_REPETIDO = "Ya existe un cliente con ese teléfono.";

    private final ClienteRepository clienteRepository;
    private final MaterialRepository materialRepository;
    private final ServicioRepository servicioRepository;
    private final TurnoRepository turnoRepository;

    public SistemaStudio(ClienteRepository clienteRepository, MaterialRepository materialRepository,
                         ServicioRepository servicioRepository, TurnoRepository turnoRepository) {
        this.clienteRepository = clienteRepository;
        this.materialRepository = materialRepository;
        this.servicioRepository = servicioRepository;
        this.turnoRepository = turnoRepository;
    }

    public Cliente crearCliente(String nombreCompleto, String email, String telefono, String notas) throws ClienteException {
        validarCliente(nombreCompleto, email, telefono);

        String telefonoNormalizado = Telefonos.normalizar(telefono);
        if (clienteRepository.existsByTelefono(telefonoNormalizado)) {
            throw new ClienteException(TELEFONO_REPETIDO);
        }
        Cliente nuevo = new Cliente(nombreCompleto.trim(), email, telefonoNormalizado, notas);
        return guardarCliente(nuevo);
    }

    public List<Cliente> listarClientes() throws ClienteException {
        return clienteRepository.findAll();
    }

    public Cliente buscarCliente(Long id) throws ClienteException {
        return clienteRepository.findById(id)
        .orElseThrow(() -> new ClienteException("Cliente no encontrado"));
    }

    public Cliente modificarCliente(Long id, String nombreCompleto, String email, String telefono, String notas) throws ClienteException {
        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> new ClienteException("Cliente no encontrado"));
        validarCliente(nombreCompleto, email, telefono);
        String telefonoNormalizado = Telefonos.normalizar(telefono);
        if (clienteRepository.existsByTelefonoAndIdNot(telefonoNormalizado, id)) {
            throw new ClienteException(TELEFONO_REPETIDO);
        }
        cliente.setNombreCompleto(nombreCompleto);
        cliente.setEmail(email);
        cliente.setTelefono(telefonoNormalizado);
        cliente.setNotas(notas);
        return guardarCliente(cliente);
    }

    // Si dos pedidos llegan a la vez, la base frena el duplicado con sus restricciones únicas
    private Cliente guardarCliente(Cliente cliente) throws ClienteException {
        try {
            return clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException e) {
            throw new ClienteException("Ya existe un cliente con ese teléfono o mail.");
        }
    }

    public void eliminarCliente(Long id) throws ClienteException {
        if (!clienteRepository.existsById(id)) {
            throw new ClienteException("Cliente no encontrado");
        }
        if (turnoRepository.existsByClienteId(id)) {
            throw new ClienteException("No se puede eliminar un cliente que tiene turnos.");
        }
        clienteRepository.deleteById(id);
    }

    public Material crearMaterial(String nombre, int stock, BigDecimal precioUnitario, String marca, Categoria categoria, int umbralMinimo) throws MaterialException {
        validarMaterial(nombre, stock, precioUnitario, marca, categoria, umbralMinimo);
        if (materialRepository.existsByNombreIgnoreCaseAndMarcaIgnoreCase(nombre, marca)) {
            throw new MaterialException("Ya existe un material con ese nombre y marca.");
        }

        Material nuevo = new Material(nombre.trim(), stock, precioUnitario, marca.trim(), categoria, umbralMinimo);
        return materialRepository.save(nuevo);
    }

    public List<Material> listarMateriales() throws MaterialException {
        return materialRepository.findAll();
    }

    public Material modificarMaterial(long id, String nombre, int stock, BigDecimal precioUnitario, String marca, Categoria categoria, int umbralMinimo) throws MaterialException {
        Material material = materialRepository.findById(id)
            .orElseThrow(() -> new MaterialException("Material no encontrado"));

        validarMaterial(nombre, stock, precioUnitario, marca, categoria, umbralMinimo);
        if (materialRepository.existsByNombreIgnoreCaseAndMarcaIgnoreCaseAndIdNot(nombre, marca, id)) {
            throw new MaterialException("Ya existe un material con ese nombre y marca.");
        }
        material.setNombre(nombre);
        material.setStock(stock);
        material.setPrecioUnitario(precioUnitario);
        material.setMarca(marca);
        material.setCategoria(categoria);
        material.setUmbralMinimo(umbralMinimo);
        return materialRepository.save(material);
    }

    public void eliminarMaterial(Long id) throws MaterialException {
        if (!materialRepository.existsById(id)) {
            throw new MaterialException("Material no encontrado");
        }
        materialRepository.deleteById(id);
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private void validarCliente(String nombreCompleto, String email, String telefono) throws ClienteException {
        if (esVacio(nombreCompleto)) {
            throw new ClienteException("El nombre completo es obligatorio.");
        }
        if (esVacio(email)) {
            throw new ClienteException("El email es obligatorio.");
        }
        if (!ValidadorEmail.esValido(email)) {
            throw new ClienteException("El email no es válido.");
        }
        if (esVacio(telefono)) {
            throw new ClienteException("El teléfono es obligatorio.");
        }
    }

    private void validarMaterial(String nombre, int stock, BigDecimal precioUnitario, String marca, Categoria categoria, int umbralMinimo) throws MaterialException {
        if (esVacio(nombre)) {
            throw new MaterialException("El nombre es obligatorio.");
        }
        if (stock < 0) {
            throw new MaterialException("El stock no puede ser negativo.");
        }
        if (precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new MaterialException("El precio unitario no puede ser negativo.");
        }
        if (esVacio(marca)) {
            throw new MaterialException("La marca es obligatoria.");
        }
        if (categoria == null) {
            throw new MaterialException("La categoría es obligatoria.");
        }
        if (umbralMinimo < 0) {
            throw new MaterialException("El umbral mínimo no puede ser negativo.");
        }
    }

    public Servicio crearServicio(String nombre, List<Usuario> esteticistasHabilitadas, int tiempoEstimado, List<Material> materiales, BigDecimal precioBase) throws ServicioException {
        if (esVacio(nombre)) {
            throw new ServicioException("El nombre es obligatorio.");
        }
        if (tiempoEstimado <= 0) {
            throw new ServicioException("El tiempo estimado debe ser mayor a cero.");
        }
        if (precioBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServicioException("El precio base no puede ser negativo.");
        }
        Servicio nuevo = new Servicio(nombre.trim(), esteticistasHabilitadas, tiempoEstimado, materiales, precioBase);
        servicioRepository.save(nuevo);
        return nuevo;
    }

    public Servicio modificarServicio(long id, String nombre, List<Usuario> esteticistasHabilitadas, int tiempoEstimado, List<Material> materiales, BigDecimal precioBase) throws ServicioException {
        Servicio servicio = servicioRepository.findById(id).orElseThrow(() -> new ServicioException("Servicio no encontrado"));
        if (esVacio(nombre)) {
            throw new ServicioException("El nombre es obligatorio.");
        }
        if(tiempoEstimado <= 0) {
            throw new ServicioException("El tiempo estimado debe ser mayor a cero.");
        }
        if(precioBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServicioException("El precio base no puede ser negativo.");
        }
        servicio.setNombre(nombre);
        servicio.setEsteticistasHabilitadas(esteticistasHabilitadas);
        servicio.setTiempoEstimado(tiempoEstimado);
        servicio.setMateriales(materiales);
        servicio.setPrecioBase(precioBase);
        return servicioRepository.save(servicio);
    }

    public void eliminarServicio(long id) throws ServicioException {
        if (!servicioRepository.existsById(id)) {
            throw new ServicioException("Servicio no encontrado");
        }
        servicioRepository.deleteById(id);
    }

    public List<Servicio> listarServicios() throws ServicioException {
        return servicioRepository.findAll();
    }
}
## src\main\java\com\kinastudio\webapp\dominio\TipoPago.java <a id="TipoPago_java"></a>

package com.kinastudio.webapp.dominio;

public enum TipoPago{
    SENA,
    SALDO
}
## src\main\java\com\kinastudio\webapp\dominio\repositorios\ServicioRepository.java <a id="ServicioRepository_java"></a>

### Dependencies

- `org.springframework.data.jpa.repository.JpaRepository`
- `com.kinastudio.webapp.dominio.Servicio`

package com.kinastudio.webapp.dominio.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

}
## src\main\java\com\kinastudio\webapp\dominio\SistemaPago.java <a id="SistemaPago_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDateTime`
- `org.springframework.stereotype.Service`
- `org.springframework.transaction.annotation.Transactional`
- `com.kinastudio.webapp.dominio.excepciones.PagoException`
- `com.kinastudio.webapp.dominio.repositorios.ClienteRepository`
- `com.kinastudio.webapp.dominio.repositorios.PagoRepository`
- `com.kinastudio.webapp.dominio.repositorios.TurnoRepository`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;

@Service
public class SistemaPago {

    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    private final TurnoRepository turnoRepository;

    public SistemaPago(PagoRepository pagoRepository, ClienteRepository clienteRepository, TurnoRepository turnoRepository) {
        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
        this.turnoRepository = turnoRepository;
    }

    @Transactional
    public Pago registrarPago(Long idTurno, MetodoPago metodoPago, BigDecimal monto,
                          LocalDateTime fechaPago, TipoPago tipo) throws PagoException {
        Turno turno = turnoRepository.findById(idTurno)
            .orElseThrow(() -> new PagoException("Turno no encontrado"));
        // las reglas de estado y de montos viven en Turno (el mismo criterio que usa SistemaAgenda)
        Pago pago = turno.registrarPago(metodoPago, monto, fechaPago, tipo, LocalDateTime.now());
        turnoRepository.save(turno);
    return pago;
    }

    public Pago modificarPago(Long id, MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo) throws PagoException {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new PagoException("Pago no encontrado"));
            pago.setMetodoPago(metodoPago);
            pago.setMonto(monto);
            pago.setFechaPago(fechaPago);
            pago.setTipo(tipo);
        return pagoRepository.save(pago);
        }
    }


## src\main\java\com\kinastudio\webapp\dominio\TipoUsuario.java <a id="TipoUsuario_java"></a>

package com.kinastudio.webapp.dominio;

public enum TipoUsuario{
    ADMINISTRADOR,
    ESTETICISTA
}
## src\main\java\com\kinastudio\webapp\dominio\Turno.java <a id="Turno_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDate`
- `java.time.LocalDateTime`
- `java.time.LocalTime`
- `java.util.ArrayList`
- `java.util.List`
- `com.kinastudio.webapp.dominio.excepciones.PagoException`
- `jakarta.persistence.CascadeType`
- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.EnumType`
- `jakarta.persistence.Enumerated`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.JoinColumn`
- `jakarta.persistence.ManyToOne`
- `jakarta.persistence.OneToMany`
- `jakarta.persistence.Table`

package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.kinastudio.webapp.dominio.excepciones.PagoException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "turno")
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_turno")
    private List<Pago> pagos = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_esteticista", nullable = false)
    private Usuario esteticista;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_servicio", nullable = false)
    private Servicio servicio;

    @Column(name = "precio_final", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioFinal;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private Estado estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "destino_senia")
    private DestinoSenia destinoSenia;

    @ManyToOne
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @Column(name = "nombre_cliente", nullable = false)
    private String nombreCliente;

    @Column(name = "mail_cliente", nullable = false)
    private String mailCliente;

    @Column(name = "telefono_cliente", nullable = false)
    private String telefonoCliente;

    @Column(name = "fecha_vencimiento_senia", nullable = false)
    private LocalDateTime fechaVencimientoSenia;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    protected Turno() {
    }

    public Turno(LocalDate fecha, LocalTime hora, Usuario esteticista, Servicio servicio, BigDecimal precioFinal,
            Cliente cliente, String nombreCliente, String mailCliente, String telefonoCliente,
            LocalDateTime fechaVencimientoSenia, LocalTime horaFin) {
        this.fecha = fecha;
        this.hora = hora;
        this.esteticista = esteticista;
        this.servicio = servicio;
        this.precioFinal = precioFinal;
        this.cliente = cliente;
        this.nombreCliente = nombreCliente;
        this.mailCliente = mailCliente;
        this.telefonoCliente = telefonoCliente;
        this.fechaVencimientoSenia = fechaVencimientoSenia;
        this.horaFin = horaFin;
        this.estado = Estado.SIN_CONFIRMAR;
    }

    public long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public List<Pago> getPagos() {
        return pagos;
    }

    public Usuario getEsteticista() {
        return esteticista;
    }

    public void setEsteticista(Usuario esteticista) {
        this.esteticista = esteticista;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public BigDecimal getPrecioFinal() {
        return precioFinal;
    }

    public void setPrecioFinal(BigDecimal precioFinal) {
        this.precioFinal = precioFinal;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public DestinoSenia getDestinoSenia() {
        return destinoSenia;
    }

    public void setDestinoSenia(DestinoSenia destinoSenia) {
        this.destinoSenia = destinoSenia;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getMailCliente() {
        return mailCliente;
    }

    public void setMailCliente(String mailCliente) {
        this.mailCliente = mailCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public LocalDateTime getFechaVencimientoSenia() {
        return fechaVencimientoSenia;
    }

    public void setFechaVencimientoSenia(LocalDateTime fechaVencimientoSenia) {
        this.fechaVencimientoSenia = fechaVencimientoSenia;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    //ESTADOS Y PAGOS:
    //Reglas (las usan SistemaPago y SistemaAgenda):
    //SIN_CONFIRMAR -> CONFIRMADO: automático al registrar una seña de al menos el 50% del precio final.
    //CONFIRMADO -> REALIZADO: automático cuando lo pagado cubre el precio final y el turno ya empezó.
    //CONFIRMADO -> NO_ASISTIO y SIN_CONFIRMAR/CONFIRMADO -> CANCELADO los decide la admin (SistemaAgenda).

    public BigDecimal totalPagado(TipoPago tipo) {
        return pagos.stream()
            .filter(p -> p.getTipo() == tipo)
            .map(Pago::getMonto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalPagado() {
        return totalPagado(TipoPago.SENA).add(totalPagado(TipoPago.SALDO));
    }

    private boolean llegaAlMinimo(BigDecimal sena) {
        return sena.multiply(BigDecimal.valueOf(2)).compareTo(precioFinal) >= 0;
    }

    public boolean empezo(LocalDateTime ahora) {
        return !LocalDateTime.of(fecha, hora).isAfter(ahora);
    }

    public boolean termino(LocalDateTime ahora) {
        return !LocalDateTime.of(fecha, horaFin).isAfter(ahora);
    }

    public Pago registrarPago(MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo,
            LocalDateTime ahora) throws PagoException {
        if(metodoPago == null || monto == null || fechaPago == null || tipo == null) {
            throw new PagoException("El método de pago, el monto, la fecha y el tipo son obligatorios.");
        }
        if(monto.signum() <= 0) {
            throw new PagoException("El monto del pago tiene que ser mayor a cero.");
        }
        if(estado == Estado.CANCELADO || estado == Estado.REALIZADO || estado == Estado.NO_ASISTIO) {
            throw new PagoException("No se pueden registrar pagos en un turno " + descripcion(estado) + ".");
        }
        if(totalPagado().add(monto).compareTo(precioFinal) > 0) {
            throw new PagoException("El pago supera lo que falta pagar del turno.");
        }
        if(tipo == TipoPago.SENA) {
            if(estado != Estado.SIN_CONFIRMAR) {
                throw new PagoException("La seña solo se registra en turnos sin confirmar.");
            }
            if(ahora.isAfter(fechaVencimientoSenia)) {
                throw new PagoException("El plazo para pagar la seña de este turno venció.");
            }
            //la seña tiene que llegar al menos al 50% del precio final
            //la seña tiene que llegar al menos al 50% del precio final
            //(salvo que se pague con saldo a favor: ahí puede quedar por debajo y el turno sigue sin confirmar)
        BigDecimal sena = totalPagado(TipoPago.SENA).add(monto);
        if(!llegaAlMinimo(sena) && metodoPago != MetodoPago.SALDO_A_FAVOR) {
            throw new PagoException("La seña tiene que ser al menos el 50% del precio del turno.");
        }
        } else {
            if(estado != Estado.CONFIRMADO) {
                throw new PagoException("El saldo solo se registra en turnos confirmados. Primero hay que pagar la seña.");
            }
        }
        Pago pago = new Pago(metodoPago, monto, fechaPago, tipo);
        pagos.add(pago);
       if(tipo == TipoPago.SENA && llegaAlMinimo(totalPagado(TipoPago.SENA))) {
            estado = Estado.CONFIRMADO;
        }
        pasarARealizadoSiCorresponde(ahora);
        return pago;
    }

    //Si el turno está confirmado, ya empezó y está pagado por completo, pasa a REALIZADO
    public boolean pasarARealizadoSiCorresponde(LocalDateTime ahora) {
        if(estado == Estado.CONFIRMADO && termino(ahora) && totalPagado().compareTo(precioFinal) >= 0) {
            estado = Estado.REALIZADO;
            return true;
        }
        return false;
    }

    private static String descripcion(Estado estado) {
        return switch (estado) {
            case CANCELADO -> "cancelado";
            case REALIZADO -> "realizado";
            case NO_ASISTIO -> "marcado como no asistió";
            case CONFIRMADO -> "confirmado";
            case SIN_CONFIRMAR -> "sin confirmar";
        };
    }
}

## src\main\java\com\kinastudio\webapp\dtos\TurnoDto.java <a id="TurnoDto_java"></a>

### Dependencies

- `java.math.BigDecimal`
- `java.time.LocalDate`
- `java.time.LocalDateTime`
- `java.time.LocalTime`
- `com.kinastudio.webapp.dominio.DestinoSenia`
- `com.kinastudio.webapp.dominio.Estado`
- `com.kinastudio.webapp.dominio.Turno`

package com.kinastudio.webapp.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.kinastudio.webapp.dominio.DestinoSenia;
import com.kinastudio.webapp.dominio.Estado;
import com.kinastudio.webapp.dominio.Turno;

public record TurnoDto(
        long id,
        LocalDate fecha,
        LocalTime hora,
        LocalTime horaFin,
        Estado estado,
        DestinoSenia destinoSenia,
        BigDecimal precioFinal,
        BigDecimal montoPagado,
        Long idEsteticista,
        String nombreEsteticista,
        long idServicio,
        String nombreServicio,
        Long idCliente,
        String telefonoCliente,
        String nombreCliente,
        String mailCliente,
        LocalDateTime fechaVencimientoSenia,
        String metodoPago
        ) {

    public TurnoDto(Turno turno) {
        this(turno.getId(),
                turno.getFecha(),
                turno.getHora(),
                turno.getHoraFin(),
                turno.getEstado(),
                turno.getDestinoSenia(),
                turno.getPrecioFinal(),
                turno.totalPagado(),
                turno.getEsteticista().getId(),
                turno.getEsteticista().getNombreCompleto(),
                turno.getServicio().getId(),
                turno.getServicio().getNombre(),
                turno.getCliente() != null ? turno.getCliente().getId() : null,
                turno.getTelefonoCliente(),
                turno.getNombreCliente(),
                turno.getMailCliente(),
                turno.getFechaVencimientoSenia(),
                turno.getPagos().isEmpty() ? null : turno.getPagos().get(0).getMetodoPago().toString()
        );
    }
}

## src\main\java\com\kinastudio\webapp\dominio\Usuario.java <a id="Usuario_java"></a>

### Dependencies

- `jakarta.persistence.Column`
- `jakarta.persistence.Entity`
- `jakarta.persistence.EnumType`
- `jakarta.persistence.Enumerated`
- `jakarta.persistence.GeneratedValue`
- `jakarta.persistence.GenerationType`
- `jakarta.persistence.Id`
- `jakarta.persistence.Table`

package com.kinastudio.webapp.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 50)
    private String nombreUsuario;

    // BCrypt genera 60 caracteres; se deja margen por si se cambia de algoritmo
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String nombreCompleto;

    @Column(length = 500)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoUsuario rol;

    // Lo exige JPA para poder armar los objetos al leerlos de la base
    protected Usuario() {
    }

    public Usuario(String email, String nombreUsuario, String passwordHash, String nombreCompleto, TipoUsuario rol) {
        this.email = email;
        this.nombreUsuario = nombreUsuario;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
    }

    public Long getId() {
        return this.id;
    }

    public String getEmail() {
        return this.email;
    }

    public String getNombreUsuario() {
        return this.nombreUsuario;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }

    public String getNombreCompleto() {
        return this.nombreCompleto;
    }

    public String getComentario() {
        return this.comentario;
    }

    public String setEmail(String email){
        return this.email = email;
    }

    public void setNombreCompleto(String nombreCompleto){
        this.nombreCompleto = nombreCompleto;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public TipoUsuario getRol() {
        return this.rol;
    }

    public void setPassword(String passwordNueva){
        this.passwordHash = passwordNueva;
    }
}
## src\main\java\com\kinastudio\webapp\dominio\repositorios\TurnoRepository.java <a id="TurnoRepository_java"></a>

### Dependencies

- `java.time.LocalDate`
- `java.time.LocalDateTime`
- `java.time.LocalTime`
- `java.util.List`
- `org.springframework.data.jpa.repository.JpaRepository`
- `org.springframework.data.jpa.repository.Query`
- `org.springframework.data.repository.query.Param`
- `com.kinastudio.webapp.dominio.Estado`
- `com.kinastudio.webapp.dominio.Turno`

package com.kinastudio.webapp.dominio.repositorios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kinastudio.webapp.dominio.Estado;
import com.kinastudio.webapp.dominio.Turno;

public interface TurnoRepository extends JpaRepository<Turno, Long>{
    List<Turno> findByEstadoAndFechaVencimientoSeniaBefore(Estado estado, LocalDateTime fecha);

    List<Turno> findByEstadoAndFechaLessThanEqual(Estado estado, LocalDate fecha);

    List<Turno> findByFechaBetweenOrderByFechaAscHoraAsc(LocalDate desde, LocalDate hasta);

    List<Turno> findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraAsc(Long idEsteticista, LocalDate desde, LocalDate hasta);

    boolean existsByClienteId(Long idCliente);

    /**
 * Cuenta los turnos de la esteticista ese dia que se pisan con el horario [hora, horaFin),
 * sin contar los del estado indicado (los cancelados) ni el turno idExcluido
 * (al modificar un turno, para que no se pise consigo mismo).
 * /
    @Query("""
        select count(t) from Turno t
        where t.esteticista.id = :idEsteticista
          and t.fecha = :fecha
          and t.estado <> :estadoExcluido
          and t.hora < :horaFin
          and t.horaFin > :hora
          and t.id <> :idExcluido
        """)
    long contarSolapamientos(@Param("idEsteticista") Long idEsteticista,
                             @Param("fecha") LocalDate fecha,
                             @Param("hora") LocalTime hora,
                             @Param("horaFin") LocalTime horaFin,
                             @Param("estadoExcluido") Estado estadoExcluido,
                             @Param("idExcluido") long idExcluido);

    /**
 * Cuenta los turnos de la clienta ese dia que se pisan con el horario [hora, horaFin),
 * sin contar los del estado indicado (los cancelados) ni el turno idExcluido
 * (al modificar un turno, para que no se pise consigo mismo).
 * /
    @Query("""
        select count(t) from Turno t
        where t.cliente.id = :idCliente
          and t.fecha = :fecha
          and t.estado <> :estadoExcluido
          and t.hora < :horaFin
          and t.horaFin > :hora
          and t.id <> :idExcluido
        """)
    long contarSolapamientosDeCliente(@Param("idCliente") Long idCliente,
                                      @Param("fecha") LocalDate fecha,
                                      @Param("hora") LocalTime hora,
                                      @Param("horaFin") LocalTime horaFin,
                                      @Param("estadoExcluido") Estado estadoExcluido,
                                      @Param("idExcluido") long idExcluido);
}
## src\main\java\com\kinastudio\webapp\dtos\UsuarioDto.java <a id="UsuarioDto_java"></a>

### Dependencies

- `com.kinastudio.webapp.dominio.TipoUsuario`
- `com.kinastudio.webapp.dominio.Usuario`

package com.kinastudio.webapp.dtos;

import com.kinastudio.webapp.dominio.TipoUsuario;
import com.kinastudio.webapp.dominio.Usuario;

public class UsuarioDto {
    private long id;
    private String email;
    private String nombreUsuario;
    private String nombreCompleto;
    private String comentario;
    private TipoUsuario rol;

    public UsuarioDto(){
    }

    public UsuarioDto(Usuario usuario){
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.nombreUsuario = usuario.getNombreUsuario();
        this.nombreCompleto = usuario.getNombreCompleto();
        this.rol = usuario.getRol();
        this.comentario = usuario.getComentario();
    }

    public long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getComentario(){
        return comentario;
    }

    public void setComentario(String comentario){
        this.comentario = comentario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public TipoUsuario getRol() {
        return rol;
    }

    public void setRol(TipoUsuario rol) {
        this.rol = rol;
    }
}

## src\main\java\com\kinastudio\webapp\config\UsuarioDetailsService.java <a id="UsuarioDetailsService_java"></a>

### Dependencies

- `java.util.Locale`
- `org.springframework.security.core.userdetails.User`
- `org.springframework.security.core.userdetails.UserDetails`
- `org.springframework.security.core.userdetails.UserDetailsService`
- `org.springframework.security.core.userdetails.UsernameNotFoundException`
- `org.springframework.stereotype.Service`
- `com.kinastudio.webapp.dominio.Usuario`
- `com.kinastudio.webapp.dominio.repositorios.UsuarioRepository`

package com.kinastudio.webapp.config;

import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.Usuario;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

/**
 * Le dice a Spring Security cómo buscar un usuario al iniciar sesión.
 * El rol queda como ROLE_ADMINISTRADOR o ROLE_ESTETICISTA.
 * /
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if(usuario == null){
            throw new UsernameNotFoundException("Usuario o contraseña incorrectos.");
        }
        //   .orElseThrow(() -> new UsernameNotFoundException("Usuario o contraseña incorrectos."));

        return User.withUsername(usuario.getNombreUsuario())
            .password(usuario.getPasswordHash())
            .roles(usuario.getRol().name().toUpperCase(Locale.ROOT))
            .build();
    }
}
## src\main\java\com\kinastudio\webapp\dominio\excepciones\TurnoException.java <a id="TurnoException_java"></a>

package com.kinastudio.webapp.dominio.excepciones;

public class TurnoException extends Exception{
    public TurnoException(String mensaje){
        super(mensaje);
    }
}

## src\main\java\com\kinastudio\webapp\dominio\excepciones\UsuarioException.java <a id="UsuarioException_java"></a>

package com.kinastudio.webapp.dominio.excepciones;

public class UsuarioException extends Exception{

    public UsuarioException(String mensaje){
        super(mensaje);
    }
}
## src\main\java\com\kinastudio\webapp\dominio\ValidadorEmail.java <a id="ValidadorEmail_java"></a>

package com.kinastudio.webapp.dominio;

//clase para validar el formato de un email y no repetir codigo
public final class ValidadorEmail {

    private ValidadorEmail() {
    }

    public static boolean esValido(String email) {
        if (email == null || email.isBlank() || email.chars().anyMatch(Character::isWhitespace)) {
            return false;
        }
        int arroba = email.indexOf('@');
        if (arroba <= 0 || arroba != email.lastIndexOf('@')) {
            return false;
        }
        String dominio = email.substring(arroba + 1);
        int punto = dominio.indexOf('.');
        return punto > 0 && !dominio.endsWith(".") && !dominio.contains("..");
    }
}

## src\main\java\com\kinastudio\webapp\dominio\repositorios\UsuarioRepository.java <a id="UsuarioRepository_java"></a>

### Dependencies

- `org.springframework.data.jpa.repository.JpaRepository`
- `com.kinastudio.webapp.dominio.Usuario`

package com.kinastudio.webapp.dominio.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByNombreUsuarioIgnoreCase(String nombreUsuario);

    boolean existsByEmailIgnoreCase(String email);

    Usuario findByNombreUsuarioIgnoreCase(String nombreUsuario);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Usuario findByEmailIgnoreCase(String email);
}

## src\main\java\com\kinastudio\webapp\WebappApplication.java <a id="WebappApplication_java"></a>

### Dependencies

- `org.springframework.boot.SpringApplication`
- `org.springframework.boot.autoconfigure.SpringBootApplication`
- `org.springframework.scheduling.annotation.EnableScheduling`

package com.kinastudio.webapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WebappApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebappApplication.class, args);
	}

}

## .gitattributes <a id="gitattributes"></a>

/mvnw text eol=lf
*.cmd text eol=crlf

## API.md <a id="API_md"></a>

# API de Kina Studio

Referencia de los endpoints del back-end (Spring Boot). Todos están bajo `/acceso`.

- **URL base en desarrollo:** `http://localhost:8080`
- **Formato de entrada:** los `POST` reciben los datos como formulario (`application/x-www-form-urlencoded`), no como JSON.
- **Formato de salida:** los endpoints que devuelven datos responden JSON. Los errores de negocio responden **texto plano** con el mensaje.

## Autenticación y seguridad

### Sesión
El login crea una sesión y el back devuelve una cookie (`JSESSIONID`). El cliente debe enviarla en cada pedido (en el front: `credential: "[REDACTED]"`). Sin sesión, los endpoints protegidos responden `401`.

### Token CSRF
Todos los `POST` exigen un token CSRF, también el login, el logout y los endpoints públicos:

1. Pedir `GET /acceso/csrf`. Devuelve el nombre del header y el token.
2. Enviar el token en ese header (`X-CSRF-TOKEN`) en el `POST`.

El token **cambia después de iniciar o cerrar sesión**, así que conviene pedirlo de nuevo antes de cada `POST`. Si falta o es inválido, la respuesta es `403`.

### CORS
El back acepta pedidos del front en `http://localhost:5173` por defecto. Para otro origen se define la variable de entorno `KINA_CORS_ORIGENES`.

### Roles
| Rol | Valor |
|---|---|
| Administrador | `ADMINISTRADOR` |
| Esteticista | `ESTETICISTA` |

## Formato de las respuestas con datos (`Commands`)

Los endpoints que devuelven un resultado envuelven la información en una lista de comandos:

```json
{
  "commands": [
    { "id": "idMensaje", "parametro": "Texto del mensaje" }
  ]
}
```

- `id` identifica qué tipo de comando es (por ejemplo `idMensaje` o `nuevoUsuario`).
- `parametro` es el contenido: un texto o un objeto, según el comando.

## Errores comunes

| Código | Cuándo | Cuerpo |
|---|---|---|
| `400` | Error de negocio (dato inválido, duplicado, etc.) | Texto plano con el mensaje, por ejemplo `La contraseña actual es incorrecta.` |
| `401` | No hay sesión iniciada (o el login es incorrecto) | Vacío, o `Usuario o contraseña incorrectos.` en el login |
| `403` | Falta el token CSRF o el rol no tiene permiso | — |

## Resumen

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/acceso/csrf` | Público | Devuelve el token CSRF |
| POST | `/acceso/login` | Público | Inicia sesión |
| POST | `/acceso/logout` | Con sesión | Cierra sesión |
| GET | `/acceso/yo` | Con sesión | Usuario con sesión iniciada |
| GET | `/acceso/perfil` | Con sesión | Datos del usuario con sesión |
| POST | `/acceso/perfil` | Con sesión | Modifica los datos del usuario con sesión |
| POST | `/acceso/cambiarPassword` | Con sesión | Cambia la contraseña del usuario con sesión |
| POST | `/acceso/registroEsteticista` | Administrador | Da de alta una esteticista |
| POST | `/acceso/recuperarPassword` | Público | Envía el enlace para recuperar la contraseña |
| POST | `/acceso/restablecerPassword` | Público | Elige una contraseña nueva con el token del enlace |

---

## GET `/acceso/csrf`

Devuelve el token CSRF. **Público.**

**Respuesta `200`**
```json
{ "headerName": "X-CSRF-TOKEN", "token": "e3b0c442-98fc-..." }
```

---

## POST `/acceso/login`

Inicia sesión. **Público.**

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `nombreUsuario` | texto | Sí | No distingue mayúsculas |
| `password` | texto | Sí | Distingue mayúsculas |

**Respuesta `200`:** sin cuerpo. Devuelve la cookie de sesión.

**Errores**
- `401` — `Usuario o contraseña incorrectos.` (es el mismo mensaje si el usuario no existe o la contraseña es incorrecta).
- `403` — falta el token CSRF.

---

## POST `/acceso/logout`

Cierra la sesión actual.

**Respuesta `200`:** sin cuerpo.

---

## GET `/acceso/yo`

Devuelve el usuario con sesión iniciada. Se usa al abrir o recargar el front.

**Respuesta `200`**
```json
{ "nombreUsuario": "ana", "rol": "ESTETICISTA" }
```

**Errores:** `401` si no hay sesión.

---

## GET `/acceso/perfil`

Devuelve los datos del usuario con sesión iniciada. La respuesta **no** va envuelta en `commands`.

**Respuesta `200`**
```json
{
  "id": 10002,
  "email": "ana@mail.com",
  "nombreUsuario": "ana",
  "nombreCompleto": "Ana Pérez",
  "rol": "ESTETICISTA"
}
```
Nunca incluye la contraseña ni su hash.

**Errores:** `401` sin sesión · `400` `Usuario no encontrado.`

---

## POST `/acceso/perfil`

Modifica los datos del usuario con sesión iniciada. El usuario se toma de la sesión, nunca de los parámetros.

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `email` | texto | Sí | Máximo 254 caracteres. No puede estar usado por otro usuario |
| `nombreCompleto` | texto | Sí | Máximo 100 caracteres |
| `comentario` | texto | No | |

**Respuesta `200`**
```json
{
  "commands": [
    {
      "id": "usuario modificado.",
      "parametro": {
        "email": "ana@mail.com",
        "nombreUsuario": "ana",
        "nombreCompleto": "Ana Pérez",
        "comentario": "",
        "rol": "ESTETICISTA"
      }
    }
  ]
}
```

**Errores `400`**
- `Usuario no encontrado.`
- `El mail no es válido.`
- `El nombre es obligatorio`
- `Algún dato supera el largo permitido.`
- `Ese mail ya está registrado.`

---

## POST `/acceso/cambiarPassword`

Cambia la contraseña del usuario con sesión iniciada. Pueden usarlo los dos roles.

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `passwordActual` | texto | Sí | Contraseña vigente |
| `passwordNueva` | texto | Sí | Máximo 72 bytes. Distinta de la actual |

**Respuesta `200`**
```json
{ "commands": [ { "id": "idMensaje", "parametro": "Contraseña modificada con éxito." } ] }
```

**Errores `400`**
- `Debe completar la contraseña actual y la nueva.`
- `La contraseña es demasiado larga.`
- `Usuario no encontrado.`
- `La contraseña actual es incorrecta.`
- `La contraseña nueva debe ser distinta a la actual.`

---

## POST `/acceso/registroEsteticista`

Da de alta una esteticista. **Solo el administrador.**

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `email` | texto | Sí | Máximo 254 caracteres. Único |
| `nombreUsuario` | texto | Sí | Máximo 50 caracteres. Único (sin distinguir mayúsculas) |
| `password` | texto | Sí | Máximo 72 bytes |
| `nombreCompleto` | texto | Sí | Máximo 100 caracteres |

**Respuesta `200`**
```json
{
  "commands": [
    {
      "id": "nuevoUsuario",
      "parametro": {
        "email": "bea@mail.com",
        "nombreUsuario": "bea",
        "nombreCompleto": "Bea Gómez",
        "comentario": "",
        "rol": "ESTETICISTA"
      }
    }
  ]
}
```

**Errores**
- `400` — `Usuario y contraseña son obligatorios.` · `El mail no es válido.` · `El nombre completo es obligatorio.` · `El mail no puede superar los 254 caracteres.` · `El nombre de usuario no puede superar los 50 caracteres.` · `El nombre completo no puede superar los 100 caracteres.` · `La contraseña es demasiado larga.` · `Ese nombre de usuario no está disponible.` · `Ese mail ya está registrado.`
- `401` — sin sesión.
- `403` — el usuario no es administrador.

---

## POST `/acceso/recuperarPassword`

Pide el enlace para recuperar la contraseña. **Público.**

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `email` | texto | Sí | Mail de la cuenta. No distingue mayúsculas |

Si el mail está registrado, se envía un mail con un enlace `<URL del front>/?token=...` que vale **30 minutos** y se puede usar **una sola vez**. Pedir un enlace nuevo invalida el anterior.

La respuesta es **igual exista o no el mail**, para no revelar qué mails están registrados.

**Respuesta `200`**
```json
{ "commands": [ { "id": "idMensaje", "parametro": "Si el mail está registrado, te enviamos un enlace para restablecer tu contraseña." } ] }
```

**Errores:** `400` `Debe ingresar el mail.`

> Si el back no tiene configurado el SMTP (`KINA_MAIL_USER` sin definir), no envía mails: escribe el enlace en la consola del back.

---

## POST `/acceso/restablecerPassword`

Elige una contraseña nueva con el token que llegó en el enlace del mail. **Público.**

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `token` | texto | Sí | El valor que está después de `?token=` en el enlace |
| `passwordNueva` | texto | Sí | Máximo 72 bytes |

**Respuesta `200`**
```json
{ "commands": [ { "id": "idMensaje", "parametro": "Contraseña restablecida con éxito." } ] }
```

**Errores `400`**
- `Debe completar la contraseña nueva.`
- `La contraseña es demasiado larga.` (el token no se gasta)
- `El enlace no es válido o expiró.` (token inexistente, vencido o ya usado)

---

## Variables de entorno del back

| Variable | Uso |
|---|---|
| `DB_USER`, `DB_PASSWORD` | Acceso a SQL Server |
| `KINA_ADMIN_EMAIL`, `KINA_ADMIN_PASSWORD` | Crean el administrador inicial al arrancar |
| `KINA_CORS_ORIGENES` | Orígenes del front permitidos (por defecto `http://localhost:5173`) |
| `KINA_MAIL_USER`, `KINA_MAIL_PASSWORD`, `KINA_MAIL_REMITENTE` | Envío de mails por SMTP |
| `KINA_FRONT_URL` | URL del front que se usa en el enlace del mail (por defecto `http://localhost:5173`) |

## CONVENCIONES.md <a id="CONVENCIONES_md"></a>

# Convenciones del proyecto

Estas reglas valen para todo el equipo. Se definieron en el Sprint 2 y se actualizan con acuerdo de las dos integrantes.

## 1. Nombres en el código

| Elemento | Formato | Ejemplo |
|---|---|---|
| Clases (Java) | PascalCase | `PagoService`, `TurnoController` |
| Métodos y variables | camelCase | `calcularSaldoRestante` |
| Constantes | MAYÚSCULAS_CON_GUIONES | `PLAZO_VENCIMIENTO_HORAS` |
| Paquetes (Java) | minúsculas, uno por módulo | `usuarios`, `agenda`, `pagos`, `stock` |
| Componentes React | PascalCase | `AgendaSemanal.jsx` |
| Archivos y carpetas del front | camelCase o kebab-case, uno solo | `agendaSemanal.js` |
| Tablas y columnas de la base | snake_case | `turno`, `clienta_id` |

Idioma: los términos del dominio van en español (`Turno`, `Clienta`, `Servicio`, `Comision`) y los términos técnicos en inglés (`Service`, `Controller`, `Repository`). Se respeta en todo el código.

## 2. Comentarios y documentación

- Se documenta con Javadoc la API pública de los servicios y los endpoints REST.
- Los comentarios en línea explican el porqué de una decisión, no qué hace la línea. Se usan sobre todo en las reglas de negocio (saldo restante, saldo a favor, comisiones, sueldos).
- No se deja código comentado ni `TODO` sin tarea asociada en Jira.

## 3. Formato automático

- Front-end: ESLint y Prettier.
- Back-end: un formateador para Java (Spotless o Checkstyle), a definir al crear el proyecto.
- El formato se revisa antes de abrir un Pull Request, para no discutir estilo en la revisión.

## 4. Ramas

Se trabaja con una rama de vida corta por funcionalidad, que sale de `main`.

| Tipo | Formato | Ejemplo |
|---|---|---|
| Funcionalidad | `feature/rfXX-descripcion-corta` | `feature/rf14-agendar-turno` |
| Corrección | `fix/descripcion-corta` | `fix/calculo-saldo-restante` |
| Documentación | `docs/descripcion-corta` | `docs/readme-inicial` |

Reglas:

- `main` siempre está estable. No se hace push directo.
- Una rama cubre uno o pocos requerimientos relacionados, no un sprint entero.
- Se actualiza con `main` antes de abrir el Pull Request, para resolver conflictos en la rama y no en `main`.
- Después del merge, la rama se elimina.
- No se usan ramas permanentes por integrante ni ramas `develop`, `release` o `hotfix`, por el tamaño del equipo.

## 5. Commits

Formato: `RF.XX: descripción en presente`

Ejemplos:

- `RF.14: valida solapamiento de turnos por esteticista`
- `RF.2: agrega bloqueo de cuenta tras 5 intentos fallidos`
- `Docs: completa README con estructura del repositorio`

Reglas:

- Un commit, un cambio con sentido. No se mezclan temas distintos.
- Si el cambio no corresponde a un requerimiento, se usa `Docs:`, `Fix:`, `Config:` o `Test:`.
- Si hay una tarea de Jira, se menciona en el cuerpo del commit.

## 6. Pull Requests

1. Se abre hacia `main` con un título que sigue el formato de los commits.
2. La descripción indica qué requerimiento cubre, qué se cambió y cómo se probó.
3. La otra integrante lo revisa y lo aprueba antes del merge. Nadie aprueba su propio Pull Request.
4. Antes de pedir revisión se verifica que:
   - el código compila,
   - pasan las pruebas,
   - el formato está aplicado,
   - no hay credenciales ni datos reales en el cambio.
5. Se mergea con *squash* para que `main` quede con un commit por funcionalidad.

## 7. Pruebas

- Las reglas de negocio llevan pruebas unitarias: saldo restante, saldo a favor, comisiones, sueldos y estados del turno.
- Toda corrección de un defecto incluye una prueba que lo reproduce.

## 8. Credenciales y datos sensibles

- Las credenciales (Mercado Pago, Azure, base de datos, servicio de mail) no se suben nunca al repositorio.
- Se guardan en variables de entorno y, en GitHub, en *Secrets*.
- Los archivos `.env` están en el `.gitignore`.
- Para pruebas se usan datos ficticios, nunca datos reales de clientas.

## 9. Estructura del repositorio

```
backend/     API REST en Spring Boot, un paquete por módulo
frontend/    Aplicación web en React
docs/        Documentación
```

## 10. Jira

- Cada tarea del backlog corresponde a uno o más requerimientos (`RF.XX`).
- Las horas se registran en Jira al terminar cada tarea.
- Los defectos se registran como incidencia de tipo *Bug*, vinculada al requerimiento afectado.

## postman\globals\workspace.globals.yaml <a id="workspace_globals_yaml"></a>

name: Globals
values: []

## mvnw <a id="mvnw"></a>

#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup batch script, version 3.3.4
#
# Optional ENV vars
# -----------------
#   JAVA_HOME - location of a JDK home dir, required when download maven via java source
#   MVNW_REPOURL - repo url base for downloading maven distribution
#   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
#   MVNW_VERBOSE - true: enable verbose log; debug: trace the mvnw script; others: silence the output
# ----------------------------------------------------------------------------

set -euf
[ "${MVNW_VERBOSE-}" != debug ] || set -x

# OS specific support.
native_path() { printf %s\\n "$1"; }
case "$(uname)" in
CYGWIN* | MINGW*)
  [ -z "${JAVA_HOME-}" ] || JAVA_HOME="$(cygpath --unix "$JAVA_HOME")"
  native_path() { cygpath --path --windows "$1"; }
  ;;
esac

# set JAVACMD and JAVACCMD
set_java_home() {
  # For Cygwin and MinGW, ensure paths are in Unix format before anything is touched
  if [ -n "${JAVA_HOME-}" ]; then
    if [ -x "$JAVA_HOME/jre/sh/java" ]; then
      # IBM's JDK on AIX uses strange locations for the executables
      JAVACMD="$JAVA_HOME/jre/sh/java"
      JAVACCMD="$JAVA_HOME/jre/sh/javac"
    else
      JAVACMD="$JAVA_HOME/bin/java"
      JAVACCMD="$JAVA_HOME/bin/javac"

      if [ ! -x "$JAVACMD" ] || [ ! -x "$JAVACCMD" ]; then
        echo "The JAVA_HOME environment variable is not defined correctly, so mvnw cannot run." >&2
        echo "JAVA_HOME is set to \"$JAVA_HOME\", but \"\$JAVA_HOME/bin/java\" or \"\$JAVA_HOME/bin/javac\" does not exist." >&2
        return 1
      fi
    fi
  else
    JAVACMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v java
    )" || :
    JAVACCMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v javac
    )" || :

    if [ ! -x "${JAVACMD-}" ] || [ ! -x "${JAVACCMD-}" ]; then
      echo "The java/javac command does not exist in PATH nor is JAVA_HOME set, so mvnw cannot run." >&2
      return 1
    fi
  fi
}

# hash string like Java String::hashCode
hash_string() {
  str="${1:-}" h=0
  while [ -n "$str" ]; do
    char="${str%"${str#?}"}"
    h=$(((h * 31 + $(LC_CTYPE=C printf %d "'$char")) % 4294967296))
    str="${str#?}"
  done
  printf %x\\n $h
}

verbose() { :; }
[ "${MVNW_VERBOSE-}" != true ] || verbose() { printf %s\\n "${1-}"; }

die() {
  printf %s\\n "$1" >&2
  exit 1
}

trim() {
  # MWRAPPER-139:
  #   Trims trailing and leading whitespace, carriage returns, tabs, and linefeeds.
  #   Needed for removing poorly interpreted newline sequences when running in more
  #   exotic environments such as mingw bash on Windows.
  printf "%s" "${1}" | tr -d '[:space:]'
}

scriptDir="$(dirname "$0")"
scriptName="$(basename "$0")"

# parse distributionUrl and optional distributionSha256Sum, requires .mvn/wrapper/maven-wrapper.properties
while IFS="=" read -r key value; do
  case "${key-}" in
  distributionUrl) distributionUrl=$(trim "${value-}") ;;
  distributionSha256Sum) distributionSha256Sum=$(trim "${value-}") ;;
  esac
done <"$scriptDir/.mvn/wrapper/maven-wrapper.properties"
[ -n "${distributionUrl-}" ] || die "cannot read distributionUrl property in $scriptDir/.mvn/wrapper/maven-wrapper.properties"

case "${distributionUrl##*/}" in
maven-mvnd-*bin.*)
  MVN_CMD=mvnd.sh _MVNW_REPO_PATTERN=/maven/mvnd/
  case "${PROCESSOR_ARCHITECTURE-}${PROCESSOR_ARCHITEW6432-}:$(uname -a)" in
  *AMD64:CYGWIN* | *AMD64:MINGW*) distributionPlatform=windows-amd64 ;;
  :Darwin*x86_64) distributionPlatform=darwin-amd64 ;;
  :Darwin*arm64) distributionPlatform=darwin-aarch64 ;;
  :Linux*x86_64*) distributionPlatform=linux-amd64 ;;
  *)
    echo "Cannot detect native platform for mvnd on $(uname)-$(uname -m), use pure java version" >&2
    distributionPlatform=linux-amd64
    ;;
  esac
  distributionUrl="${distributionUrl%-bin.*}-$distributionPlatform.zip"
  ;;
maven-mvnd-*) MVN_CMD=mvnd.sh _MVNW_REPO_PATTERN=/maven/mvnd/ ;;
*) MVN_CMD="mvn${scriptName#mvnw}" _MVNW_REPO_PATTERN=/org/apache/maven/ ;;
esac

# apply MVNW_REPOURL and calculate MAVEN_HOME
# maven home pattern: ~/.m2/wrapper/dists/{apache-maven-<version>,maven-mvnd-<version>-<platform>}/<hash>
[ -z "${MVNW_REPOURL-}" ] || distributionUrl="$MVNW_REPOURL$_MVNW_REPO_PATTERN${distributionUrl#*"$_MVNW_REPO_PATTERN"}"
distributionUrlName="${distributionUrl##*/}"
distributionUrlNameMain="${distributionUrlName%.*}"
distributionUrlNameMain="${distributionUrlNameMain%-bin}"
MAVEN_USER_HOME="${MAVEN_USER_HOME:-${HOME}/.m2}"
MAVEN_HOME="${MAVEN_USER_HOME}/wrapper/dists/${distributionUrlNameMain-}/$(hash_string "$distributionUrl")"

exec_maven() {
  unset MVNW_VERBOSE MVNW_USERNAME MVNW_PASSWORD MVNW_REPOURL || :
  exec "$MAVEN_HOME/bin/$MVN_CMD" "$@" || die "cannot exec $MAVEN_HOME/bin/$MVN_CMD"
}

if [ -d "$MAVEN_HOME" ]; then
  verbose "found existing MAVEN_HOME at $MAVEN_HOME"
  exec_maven "$@"
fi

case "${distributionUrl-}" in
*?-bin.zip | *?maven-mvnd-?*-?*.zip) ;;
*) die "distributionUrl is not valid, must match *-bin.zip or maven-mvnd-*.zip, but found '${distributionUrl-}'" ;;
esac

# prepare tmp dir
if TMP_DOWNLOAD_DIR="$(mktemp -d)" && [ -d "$TMP_DOWNLOAD_DIR" ]; then
  clean() { rm -rf -- "$TMP_DOWNLOAD_DIR"; }
  trap clean HUP INT TERM EXIT
else
  die "cannot create temp dir"
fi

mkdir -p -- "${MAVEN_HOME%/*}"

# Download and Install Apache Maven
verbose "Couldn't find MAVEN_HOME, downloading and installing it ..."
verbose "Downloading from: $distributionUrl"
verbose "Downloading to: $TMP_DOWNLOAD_DIR/$distributionUrlName"

# select .zip or .tar.gz
if ! command -v unzip >/dev/null; then
  distributionUrl="${distributionUrl%.zip}.tar.gz"
  distributionUrlName="${distributionUrl##*/}"
fi

# verbose opt
__MVNW_QUIET_WGET=--quiet __MVNW_QUIET_CURL=--silent __MVNW_QUIET_UNZIP=-q __MVNW_QUIET_TAR=''
[ "${MVNW_VERBOSE-}" != true ] || __MVNW_QUIET_WGET='' __MVNW_QUIET_CURL='' __MVNW_QUIET_UNZIP='' __MVNW_QUIET_TAR=v

# normalize http auth
case "${MVNW_PASSWORD:+has-password}" in
'') MVNW_USERNAME='' MVNW_PASSWORD= "[REDACTED]" ;;
has-password) [ -n "${MVNW_USERNAME-}" ] || MVNW_USERNAME='' MVNW_PASSWORD= "[REDACTED]" ;;
esac

if [ -z "${MVNW_USERNAME-}" ] && command -v wget >/dev/null; then
  verbose "Found wget ... using wget"
  wget ${__MVNW_QUIET_WGET:+"$__MVNW_QUIET_WGET"} "$distributionUrl" -O "$TMP_DOWNLOAD_DIR/$distributionUrlName" || die "wget: Failed to fetch $distributionUrl"
elif [ -z "${MVNW_USERNAME-}" ] && command -v curl >/dev/null; then
  verbose "Found curl ... using curl"
  curl ${__MVNW_QUIET_CURL:+"$__MVNW_QUIET_CURL"} -f -L -o "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "curl: Failed to fetch $distributionUrl"
elif set_java_home; then
  verbose "Falling back to use Java to download"
  javaSource="$TMP_DOWNLOAD_DIR/Downloader.java"
  targetZip="$TMP_DOWNLOAD_DIR/$distributionUrlName"
  cat >"$javaSource" <<-END
	public class Downloader extends java.net.Authenticator
	{
	  protected java.net.PasswordAuthentication getPasswordAuthentication()
	  {
	    return new java.net.PasswordAuthentication( System.getenv( "MVNW_USERNAME" ), System.getenv( "MVNW_PASSWORD" ).toCharArray() );
	  }
	  public static void main( String[] args ) throws Exception
	  {
	    setDefault( new Downloader() );
	    java.nio.file.Files.copy( java.net.URI.create( args[0] ).toURL().openStream(), java.nio.file.Paths.get( args[1] ).toAbsolutePath().normalize() );
	  }
	}
	END
  # For Cygwin/MinGW, switch paths to Windows format before running javac and java
  verbose " - Compiling Downloader.java ..."
  "$(native_path "$JAVACCMD")" "$(native_path "$javaSource")" || die "Failed to compile Downloader.java"
  verbose " - Running Downloader.java ..."
  "$(native_path "$JAVACMD")" -cp "$(native_path "$TMP_DOWNLOAD_DIR")" Downloader "$distributionUrl" "$(native_path "$targetZip")"
fi

# If specified, validate the SHA-256 sum of the Maven distribution zip file
if [ -n "${distributionSha256Sum-}" ]; then
  distributionSha256Result=false
  if [ "$MVN_CMD" = mvnd.sh ]; then
    echo "Checksum validation is not supported for maven-mvnd." >&2
    echo "Please disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties." >&2
    exit 1
  elif command -v sha256sum >/dev/null; then
    if echo "$distributionSha256Sum  $TMP_DOWNLOAD_DIR/$distributionUrlName" | sha256sum -c - >/dev/null 2>&1; then
      distributionSha256Result=true
    fi
  elif command -v shasum >/dev/null; then
    if echo "$distributionSha256Sum  $TMP_DOWNLOAD_DIR/$distributionUrlName" | shasum -a 256 -c >/dev/null 2>&1; then
      distributionSha256Result=true
    fi
  else
    echo "Checksum validation was requested but neither 'sha256sum' or 'shasum' are available." >&2
    echo "Please install either command, or disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties." >&2
    exit 1
  fi
  if [ $distributionSha256Result = false ]; then
    echo "Error: Failed to validate Maven distribution SHA-256, your Maven distribution might be compromised." >&2
    echo "If you updated your Maven version, you need to update the specified distributionSha256Sum property." >&2
    exit 1
  fi
fi

# unzip and move
if command -v unzip >/dev/null; then
  unzip ${__MVNW_QUIET_UNZIP:+"$__MVNW_QUIET_UNZIP"} "$TMP_DOWNLOAD_DIR/$distributionUrlName" -d "$TMP_DOWNLOAD_DIR" || die "failed to unzip"
else
  tar xzf${__MVNW_QUIET_TAR:+"$__MVNW_QUIET_TAR"} "$TMP_DOWNLOAD_DIR/$distributionUrlName" -C "$TMP_DOWNLOAD_DIR" || die "failed to untar"
fi

# Find the actual extracted directory name (handles snapshots where filename != directory name)
actualDistributionDir=""

# First try the expected directory name (for regular distributions)
if [ -d "$TMP_DOWNLOAD_DIR/$distributionUrlNameMain" ]; then
  if [ -f "$TMP_DOWNLOAD_DIR/$distributionUrlNameMain/bin/$MVN_CMD" ]; then
    actualDistributionDir="$distributionUrlNameMain"
  fi
fi

# If not found, search for any directory with the Maven executable (for snapshots)
if [ -z "$actualDistributionDir" ]; then
  # enable globbing to iterate over items
  set +f
  for dir in "$TMP_DOWNLOAD_DIR"/*; do
    if [ -d "$dir" ]; then
      if [ -f "$dir/bin/$MVN_CMD" ]; then
        actualDistributionDir="$(basename "$dir")"
        break
      fi
    fi
  done
  set -f
fi

if [ -z "$actualDistributionDir" ]; then
  verbose "Contents of $TMP_DOWNLOAD_DIR:"
  verbose "$(ls -la "$TMP_DOWNLOAD_DIR")"
  die "Could not find Maven distribution directory in extracted archive"
fi

verbose "Found extracted Maven distribution directory: $actualDistributionDir"
printf %s\\n "$distributionUrl" >"$TMP_DOWNLOAD_DIR/$actualDistributionDir/mvnw.url"
mv -- "$TMP_DOWNLOAD_DIR/$actualDistributionDir" "$MAVEN_HOME" || [ -d "$MAVEN_HOME" ] || die "fail to move MAVEN_HOME"

clean || :
exec_maven "$@"

## .postman\resources.yaml <a id="resources_yaml"></a>

# Use this workspace to collaborate
workspace:
  id: c97d4de5-db35-49ee-881e-e04389f37538

# All resources in the `postman/` folder are automatically registered in Local View.
# Point to additional files outside the `postman/` folder to register them individually. Example:
#localResources:
#  collections:
#    - ../tests/E2E Test Collection/
## Code Visualization


### Architecture and Relationships

These diagrams visualize code relationships at different levels of abstraction.

### File Dependencies

This diagram shows dependencies between individual source files.

#

Below is a visualization of file dependencies in the codebase:

```mermaid
graph LR
  F1_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Cliente.java["Cliente.java"]
  F2_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_ClienteDto.java["ClienteDto.java"]
  F3_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_BloqueoHorario.java["BloqueoHorario.java"]
  F4_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_pom.xml["pom.xml"]
  F5_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_BloqueoHorarioDto.java["BloqueoHorarioDto.java"]
  F6_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_SistemaAgenda.java["SistemaAgenda.java"]
  F7_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_BloqueoHorarioRepository.java["BloqueoHorarioRepository.java"]
  F8_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_.gitignore[".gitignore"]
  F9_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_README.md["README.md"]
  F10_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\config_AdministradorInicial.java["AdministradorInicial.java"]
  F11_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Caja.java["Caja.java"]
  F12_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Comision.java["Comision.java"]
  F13_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_ClienteRepository.java["ClienteRepository.java"]
  F14_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Categoria.java["Categoria.java"]
  F15_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\excepciones_ClienteException.java["ClienteException.java"]
  F16_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_Commands.java["Commands.java"]
  F17_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_Command.java["Command.java"]
  F18_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_DestinoSenia.java["DestinoSenia.java"]
  F19_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\config_ConfiguracionCors.java["ConfiguracionCors.java"]
  F20_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_ConexionNavegador.java["ConexionNavegador.java"]
  F21_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Material.java["Material.java"]
  F22_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_MaterialDto.java["MaterialDto.java"]
  F23_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Estado.java["Estado.java"]
  F24_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Fachada.java["Fachada.java"]
  F25_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\excepciones_MaterialException.java["MaterialException.java"]
  F26_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_MetodoPago.java["MetodoPago.java"]
  F27_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Notificacion.java["Notificacion.java"]
  F28_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Pago.java["Pago.java"]
  F29_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_MaterialRepository.java["MaterialRepository.java"]
  F30_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_GlobalExceptionHandler.java["GlobalExceptionHandler.java"]
  F31_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_PagoDto.java["PagoDto.java"]
  F32_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_PresentadorCliente.java["PresentadorCliente.java"]
  F33_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Servicio.java["Servicio.java"]
  F34_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\excepciones_PagoException.java["PagoException.java"]
  F35_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_PagoRepository.java["PagoRepository.java"]
  F36_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\config_SecurityConfig.java["SecurityConfig.java"]
  F37_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_PresentadorAgenda.java["PresentadorAgenda.java"]
  F38_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_PresentadorStudio.java["PresentadorStudio.java"]
  F39_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_PresentadorPago.java["PresentadorPago.java"]
  F40_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\presentadores_PresentadorAcceso.java["PresentadorAcceso.java"]
  F41_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_ServicioDto.java["ServicioDto.java"]
  F42_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_SistemaAcceso.java["SistemaAcceso.java"]
  F43_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_ServicioEmail.java["ServicioEmail.java"]
  F44_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_ServicioEmailSmtp.java["ServicioEmailSmtp.java"]
  F45_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\excepciones_ServicioException.java["ServicioException.java"]
  F46_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Telefonos.java["Telefonos.java"]
  F47_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_TipoPago.java["TipoPago.java"]
  F48_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_SistemaStudio.java["SistemaStudio.java"]
  F49_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_ServicioRepository.java["ServicioRepository.java"]
  F50_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_SistemaPago.java["SistemaPago.java"]
  F51_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_TipoUsuario.java["TipoUsuario.java"]
  F52_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Turno.java["Turno.java"]
  F53_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_TurnoDto.java["TurnoDto.java"]
  F54_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_Usuario.java["Usuario.java"]
  F55_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_TurnoRepository.java["TurnoRepository.java"]
  F56_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\excepciones_TurnoException.java["TurnoException.java"]
  F57_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dtos_UsuarioDto.java["UsuarioDto.java"]
  F58_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\config_UsuarioDetailsService.java["UsuarioDetailsService.java"]
  F59_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\excepciones_UsuarioException.java["UsuarioException.java"]
  F60_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio\repositorios_UsuarioRepository.java["UsuarioRepository.java"]
  F61_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp\dominio_ValidadorEmail.java["ValidadorEmail.java"]
  F62_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\src\main\java\com\kinastudio\webapp_WebappApplication.java["WebappApplication.java"]
  F63_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_.gitattributes[".gitattributes"]
  F64_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_API.md["API.md"]
  F65_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_CONVENCIONES.md["CONVENCIONES.md"]
  F66_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\postman\globals_workspace.globals.yaml["workspace.globals.yaml"]
  F67_c:\Users\emili\Documents\GitHub\kinaStudio-springboot_mvnw["mvnw"]
  F68_c:\Users\emili\Documents\GitHub\kinaStudio-springboot\.postman_resources.yaml["resources.yaml"]
```

### Class Relationships

This diagram shows inheritance and associations between classes.

```mermaid
classDiagram
  class Cliente
  class ClienteDto
  class BloqueoHorario
  class BloqueoHorarioDto
  class SistemaAgenda
  class BloqueoHorarioRepository
  class AdministradorInicial
  class Caja
  class Comision
  class ClienteRepository
  class Categoria
  class ClienteException
  class Commands
  class Command
  class DestinoSenia
  class ConfiguracionCors
  class ConexionNavegador
  class Material
  class MaterialDto
  class Estado
  class Fachada
  class MaterialException
  class MetodoPago
  class Notificacion
  class Pago
  class MaterialRepository
  class GlobalExceptionHandler
  class PagoDto
  class PresentadorCliente
  class Servicio
  class PagoException
  class PagoRepository
  class SecurityConfig
  class PresentadorAgenda
  class PresentadorStudio
  class PresentadorPago
  class PresentadorAcceso
  class ServicioDto
  class SistemaAcceso
  class ServicioEmail
  class ServicioEmailSmtp
  class ServicioException
  class Telefonos
  class TipoPago
  class SistemaStudio
  class ServicioRepository
  class SistemaPago
  class TipoUsuario
  class Turno
  class TurnoDto
  class Usuario
  class TurnoRepository
  class TurnoException
  class UsuarioDto
  class UsuarioDetailsService
  class UsuarioException
  class UsuarioRepository
  class ValidadorEmail
  class WebappApplication
```


```mermaid
graph LR
A["Main"] --> B["Utils"]
```

<!-- TEST VISUALIZATION MARKER -->

```mermaid
graph LR
A["Main"] --> B["Utils"]
```
