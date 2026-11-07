package com.urnaeletronica.service;

import com.urnaeletronica.model.Cargo;
import com.urnaeletronica.model.TipoVoto;
import com.urnaeletronica.model.Voto;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//Responsabilidade: contar os votos de um cargo (sem Swing, para ser testável).

public class ApuracaoService {

    //Votos válidos de cada candidato: número do candidato -> quantidade
    public Map<Integer, Long> apurarPorCandidato(List<Voto> votos, Cargo cargo) {
        return votos.stream()
            .filter(v -> v.getCargo() == cargo && v.getTipo() == TipoVoto.VALIDO)
            .collect(Collectors.groupingBy(Voto::getNumeroCandidato, Collectors.counting()));
    }

    //Total de votos de um tipo (BRANCO ou NULO) no cargo
    public long contar(List<Voto> votos, Cargo cargo, TipoVoto tipo) {
        return votos.stream()
            .filter(v -> v.getCargo() == cargo && v.getTipo() == tipo)
            .count();
    }
}
