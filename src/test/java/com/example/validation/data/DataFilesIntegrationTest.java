package com.example.validation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.example.qa.data.DataFileManager;
import com.example.qa.data.DataFiles;

class DataFilesIntegrationTest {
	@Test
	void memeScenarioPourExcelEtCsv(@TempDir Path directory) {
		for (DataFileManager data : List.of(DataFiles.csv(directory.resolve("jeu.csv")),
				DataFiles.excel(directory.resolve("jeu.xlsx")))) {
			String texte = "Été, \"Paris\"\nsuite";
			data.writeRows("Clients", List.of(Map.of("nom", texte), Map.of("id", "002")));
			var rows = data.readRows("Clients");
			assertEquals(List.of("nom", "id"), new ArrayList<>(rows.get(0).keySet()));
			assertEquals(Map.of("nom", texte, "id", ""), rows.get(0));
			assertEquals("", data.getValue(1, "nom"));
			assertEquals("002", data.getValue(1, "id"));
		}
	}

	@Test
	void jeuContratAvecDatesRelatives(@TempDir Path directory) throws java.io.IOException {
		Path file = directory.resolve("contrats.csv");
		String headers = "ID;nom;prenom;num_contrat;date_naissance;date_debut_contrat;sexe;ville";
		java.nio.file.Files.writeString(file, headers + "\n10;Martin;Anne;001;a-34;m+1;F;Paris");
		var data = DataFiles.csv(file, ';');
		var template = data.readRows().get(0);
		var reference = java.time.LocalDate.of(2024, 1, 31);
		data.writeRows(DataFiles.generateRows(template, 2, reference));
		assertEquals(headers, java.nio.file.Files.readAllLines(file).get(0));
		assertEquals("11", data.getValue(1, "ID"));
		assertEquals("31/01/1990", data.getValue(0, "date_naissance"));
		assertEquals("29/02/2024", data.getValue(1, "date_debut_contrat"));
		assertEquals("31/01/2024", DataFiles.generateRows(Map.of("jour", "j+0"), 1, reference).get(0).get("jour"));
	}
}
