package br.com.cloudtech.models;

public record Livro(Long id, String titulo, String autor, String editora, int ano, String categoria, String status) { }
