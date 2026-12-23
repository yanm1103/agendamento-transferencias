package com.scheduling.transfers.fee;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;

@ConfigurationProperties("fees")
@ConstructorBinding
public class FeeProperties {

    private final List<FeeBracket> brackets;

    public FeeProperties(List<FeeBracket> brackets) {
        if (brackets == null || brackets.isEmpty()) {
            throw new IllegalArgumentException("At least one fee bracket is required");
        }
        rejectOverlaps(brackets);
        this.brackets = List.copyOf(brackets);
    }

    public List<FeeBracket> getBrackets() {
        return brackets;
    }

    public int getFirstDay() {
        return brackets.stream().mapToInt(FeeBracket::getFromDay).min().getAsInt();
    }

    public int getLastDay() {
        return brackets.stream().mapToInt(FeeBracket::getToDay).max().getAsInt();
    }

    // Validando na inicialização pois, com faixas sobrepostas, um mesmo dia teria duas taxas possíveis.
    // É melhor a aplicação não subir do que cobrar um valor errado sem ninguém perceber.
    private static void rejectOverlaps(List<FeeBracket> brackets) {
        for (int i = 0; i < brackets.size(); i++) {
            for (int j = i + 1; j < brackets.size(); j++) {
                if (brackets.get(i).overlaps(brackets.get(j))) {
                    throw new IllegalArgumentException(
                            "Overlapping fee brackets: " + brackets.get(i) + " and " + brackets.get(j));
                }
            }
        }
    }
}
