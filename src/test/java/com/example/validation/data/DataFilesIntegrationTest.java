package com.example.validation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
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
	void tabularFilesPreserveHeadersAndValues(@TempDir Path directory) {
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
	void persistContractReferenceInExistingCsv(@TempDir Path directory) throws IOException {
		Path file = directory.resolve("ContratTest.csv");
		Files.writeString(file, "ID;nom;prenom;num_contrat;date_naissance\n"
				+ "1;Martin;Anne;;31/01/1990\n2;Dupont;Zoé;000007;02/02/1992\n");
		DataFileManager data = DataFiles.csv(file, ';');
		String lastName = data.getValue(0, "nom");
		String firstName = data.getValue(0, "prenom");
		assertEquals("Martin", lastName);
		assertEquals("Anne", firstName);

		String contractReference = "000042";
		data.setValue(0, "num_contrat", contractReference);
		assertEquals(contractReference, data.getValue(0, "num_contrat"));

		DataFileManager nextScenario = DataFiles.csv(file, ';');
		assertEquals(contractReference, nextScenario.getValue(0, "num_contrat"));
		assertEquals("31/01/1990", nextScenario.getValue(0, "date_naissance"));
		assertEquals("000007", nextScenario.getValue(1, "num_contrat"));
	}
}
