package br.uniceub.ea.sistema_agendamento_salas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@EnableScheduling
@SpringBootApplication
public class SistemaAgendamentoSalasApplication {

    public static void main(String[] args) {
        SpringApplication.run(SistemaAgendamentoSalasApplication.class, args);
    }

}
