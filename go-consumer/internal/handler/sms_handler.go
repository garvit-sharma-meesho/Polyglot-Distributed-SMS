package handler

import (
	"encoding/json"
	"log"
	"net/http"

	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/service"
	"github.com/gorilla/mux"
)

type SmsHandler struct {
	service service.SmsService
}

func NewSmsHandler(svc service.SmsService) *SmsHandler {
	return &SmsHandler{service: svc}
}

func (h *SmsHandler) GetUserMessages(w http.ResponseWriter, r *http.Request) {

	vars := mux.Vars(r)
	userID := vars["user_id"]

	log.Printf("Fetching messages for user: %s", userID)

	messages, err := h.service.GetMessageForUser(r.Context(), userID)

	if err != nil {
		http.Error(w, "Failed to fetch messages", http.StatusInternalServerError)
		return
	}

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(messages)
}
