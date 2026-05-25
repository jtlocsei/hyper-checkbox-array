(ns hyper-checkbox-array.core
  (:require [hyper.core :as h]))


(defn page
  [_]
  (let [ids* (h/signal :ids [] #_["", "", ""])]
    [:main
     [:h1 "Hyper checkbox array repro"]
     [:p "Click a checkbox and watch the signal dump below."]
     [:label
      [:input {:type "checkbox"
               :value "a"
               :data-bind ids*}]
      " a"]
     [:br]
     [:label
      [:input {:type "checkbox"
               :value "b"
               :data-bind ids*}]
      " b"]
     [:br]
     [:label
      [:input {:type "checkbox"
               :value "c"
               :data-bind ids*}]
      " c"]
     [:pre {:data-json-signals ""}]]))


(def routes
  [["/" {:name :home
         :get #'page}]])


(defonce server* (atom nil))


(defn stop!
  []
  (when-let [server @server*]
    (h/stop! server)
    (reset! server* nil)))
(comment
  (stop!)
  :_)


(defn start!
  []
  (stop!)
  (let [server (h/start! (h/create-handler #'routes) {:port 4001})]
    (reset! server* server)
    server))
(comment
  (start!)
  :_)


(defn -main
  [& _args]
  (start!)
  (println "Hyper checkbox array repro running on http://localhost:4001"))

