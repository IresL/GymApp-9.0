package com.gym.workload.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "trainer_training_summary")
@CompoundIndexes({
        @CompoundIndex(name = "first_last_idx", def = "{'trainerFirstName': 1, 'trainerLastName': 1}")
})
public class TrainerTrainingSummary {

    @Id
    private String id;

    @Indexed(unique = true)
    private String trainerUsername;

    private String trainerFirstName;
    private String trainerLastName;

    /**
     * Trainer status (active/inactive).
     */
    private boolean trainerStatus;

    /**
     * List of years with monthly summaries.
     */
    private List<YearSummary> years = new ArrayList<>();
}
