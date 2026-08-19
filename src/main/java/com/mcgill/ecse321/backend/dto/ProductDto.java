package com.mcgill.ecse321.backend.dto;

public class ProductDto {

        private int id;
        private String name;

        private String description;

        private Double price;

        private int availableQuantity;

        private String size;

        private String color;

        private String category;

        public ProductDto(int id, String name, String description, double price, int availableQuantity, String size, String color, String category) {
                this.id = id;
                this.name = name;
                this.description = description;
                this.price = price;
                this.availableQuantity = availableQuantity;
                this.size = size;
                this.color = color;
                this.category = category;
        }

        public int getId() {
                return id;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }

        public int getAvailableQuantity() {return availableQuantity;}
        public void setAvailableQuantity(int newAvailableQuantity) {this.availableQuantity = newAvailableQuantity;}

        public String getSize() { return size; }
        public void setSize(String size) { this.size = size; }

        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

}
