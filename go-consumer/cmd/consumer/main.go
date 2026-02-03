package main

import (
	"context"
	"log"
	"net/http"
	"os"
	"os/signal"
	"syscall"

	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/handler"
	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/queue"
	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/service"
	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/storage"
	"github.com/gorilla/mux"
)

func main() {
	repo, err := storage.NewMongoRepository("mongodb://localhost:27017", "sms_db", "logs")

	if err != nil {
		log.Fatalf("Failed to init storage: %v", err)
	}
	defer repo.Close()

	// Initialize Service (Business Layer)
	smsService := service.NewSmsService(repo)

	// Initialize Handler (Transport Layer)
	smsHandler := handler.NewSmsHandler(smsService)

	// Initialize Kafka Consumer
	consumer := queue.NewKafkaConsumer([]string{"localhost:9092"}, "sms-logs", "go-group", repo)

	// Start Kafka Consumer in a Goroutine (Background)
	ctx, cancel := context.WithCancel(context.Background())
	go func() {
		if err := consumer.Start(ctx); err != nil {
			log.Printf("Consumer error: %v", err)
		}
	}()

	//Setup HTTP Router
	r := mux.NewRouter()
	r.HandleFunc("/api/v1/user/{user_id}/messages", smsHandler.GetUserMessages).Methods("GET")

	// Start HTTP Server in a Goroutine
	srv := &http.Server{
		Addr:    ":8082",
		Handler: r,
	}
	go func() {
		log.Println("HTTP Server starting on :8082")
		if err := srv.ListenAndServe(); err != nil && err != http.ErrServerClosed {
			log.Fatalf("Listen error: %v", err)
		}
	}()

	// Graceful Shutdown logic
	stop := make(chan os.Signal, 1)
	signal.Notify(stop, os.Interrupt, syscall.SIGTERM)
	<-stop

	log.Println("Shutting down gracefully...")
	cancel()
	srv.Shutdown(context.Background())
}
