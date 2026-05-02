(ns app.server
  (:require [app.users :as users]
            [muuntaja.core :as m]
            [reitit.ring :as ring]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [ring.adapter.jetty :as jetty]))

(defn- serialize [user]
  (when user
    {:id         (str (:user/id user))
     :name       (:user/name user)
     :email      (:user/email user)
     :created-at (str (:user/created-at user))}))

(defn- routes [conn]
  [["/users"
    {:get  {:handler (fn [_]
                       {:status 200
                        :body   (mapv serialize (users/find-all conn))})}
     :post {:handler (fn [{:keys [body-params]}]
                       {:status 201
                        :body   (serialize (users/create! conn body-params))})}}]

   ["/users/:id"
    {:get    {:handler (fn [{:keys [path-params]}]
                         (if-let [user (users/find-by-id conn (:id path-params))]
                           {:status 200 :body (serialize user)}
                           {:status 404 :body {:error "User not found"}}))}

     :put    {:handler (fn [{:keys [path-params body-params]}]
                         (if-let [user (users/update! conn (:id path-params) body-params)]
                           {:status 200 :body (serialize user)}
                           {:status 404 :body {:error "User not found"}}))}

     :delete {:handler (fn [{:keys [path-params]}]
                         (users/delete! conn (:id path-params))
                         {:status 204})}}]])

(defn make-app [conn]
  (ring/ring-handler
   (ring/router
    (routes conn)
    {:data {:muuntaja   m/instance
            :middleware [muuntaja/format-middleware]}})
   (ring/create-default-handler)))

(defn start! [conn port]
  (println (str "Server listening on port " port))
  (jetty/run-jetty (make-app conn) {:port port :join? false}))
