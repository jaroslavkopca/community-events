#!/bin/bash
mvn clean verify sonar:sonar `
  "-Dsonar.projectKey=community-events" `
  "-Dsonar.host.url=http://localhost:9000" `
  "-Dsonar.login=sqp_a8c98ab9acedbd31c11422a905e69769ec3be0a5"
