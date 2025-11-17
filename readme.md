# FlowX - Reactive State & Event Framework for Java

[![Java](https://img.shields.io/badge/Java-8%2B-blue.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Thread-Safe](https://img.shields.io/badge/Thread--Safe-100%25-green.svg)]()

A lightweight, reactive framework for building decoupled Java desktop applications (Swing, JavaFX). FlowX eliminates tight coupling between UI components through reactive state management and event-driven architecture.

---

## 📋 Table of Contents

- [The Problem](#-the-problem)
- [The Solution](#-the-solution)
- [Quick Start](#-quick-start)
- [Core Concepts](#-core-concepts)
- [Project Structure](#-project-structure)
- [Complete Examples](#-complete-examples)
- [API Reference](#-api-reference)
- [Best Practices](#-best-practices)
- [Thread Safety](#-thread-safety)
- [Testing](#-testing)

---

## 🔴 The Problem

Traditional Java desktop applications suffer from:

```java
// ❌ TIGHT COUPLING NIGHTMARE
public class EditorPanel {
    private PreviewPanel previewPanel;  // Direct reference!
    private StatusBar statusBar;        // Another reference!
    
    public EditorPanel(PreviewPanel preview, StatusBar status) {
        this.previewPanel = preview;    // Constructor hell
        this.statusBar = status;
    }
    
    private void onTextChange(String text) {
        previewPanel.updatePreview(text);  // Direct call
        statusBar.updateStatus("Modified"); // Tight coupling
    }
}

// PreviewPanel now depends on EditorPanel, EditorPanel depends on PreviewPanel...
// Circular dependencies, hard to test, impossible to refactor!
```

**Common Problems:**
- ❌ "Constructor hell" - passing references everywhere
- ❌ "Getter hell" - chains of `getParent().getSibling().getData()`
- ❌ Circular dependencies between components
- ❌ Hard to test in isolation
- ❌ Brittle code that breaks easily when refactoring

---

## ✅ The Solution

FlowX provides **reactive state management** and **event-driven communication**:

```java
// ✅ ZERO COUPLING - Clean & Maintainable
public class EditorPanel {
    private final Store store = Flow.get().store("document");
    
    private void onTextChange(String text) {
        // Just update the state - that's it!
        store.set("content", text);
    }
}

public class PreviewPanel {
    // No reference to EditorPanel needed!
    public PreviewPanel() {
        Store store = Flow.get().store("document");
        
        // React to state changes automatically
        store.observe("content", String.class, content -> {
            updatePreview(content);
        });
    }
}

// PreviewPanel and EditorPanel don't know about each other!
// Easy to test, easy to refactor, zero coupling!
```

**Benefits:**
- ✅ **Total Decoupling** - Components don't know about each other
- ✅ **Reactive State** - Single source of truth
- ✅ **Thread-Safe** - Safe for concurrent access
- ✅ **UI-Agnostic** - Works with Swing, JavaFX, or any framework
- ✅ **Memory-Safe** - Built-in subscription management prevents leaks

---

## 🚀 Quick Start

### 30-Second Example

```java
import com.roelias.flowx.Flow;
import com.roelias.flowx.api.*;

// 1. Get a Store (reactive state container)
Store store = Flow.get().store("my-app");

// 2. Component A: Update state
store.set("username", "Alice");

// 3. Component B: React to changes (in a different class, no coupling!)
Subscription sub = store.observe("username", String.class, username -> {
    System.out.println("Username changed to: " + username);
    // Output: Username changed to: Alice
});

// 4. Update state again
store.set("username", "Bob");
// Output: Username changed to: Bob

// 5. Cleanup (prevent memory leaks)
sub.unsubscribe();
```

---

## 🏗️ Core Concepts

### 1. Flow - The Entry Point

`Flow` is the **singleton gateway** to all FlowX functionality.

```java
Flow flow = Flow.get(); // Get singleton instance

Store store = flow.store("user-session");    // Get/create a Store
EventBus bus = flow.bus("app-events");       // Get/create an EventBus

flow.clearStore("user-session");             // Clear specific Store
flow.clearAll();                             // Clear everything (shutdown)
```

### 2. Store - Reactive State Container

A `Store` is a **reactive key-value map**. When you update a value, all observers are notified automatically.

```java
Store store = Flow.get().store("app-state");

// Write state
store.set("count", 10);
store.set("username", "Alice");

// Read state (non-reactive)
Integer count = store.get("count", Integer.class);
String name = store.getOrDefault("username", String.class, "Guest");

// Observe state (reactive) - gets current value immediately + all updates
Subscription sub = store.observe("count", Integer.class, newCount -> {
    System.out.println("Count is now: " + newCount);
});

// Remove a key
store.remove("count"); // Observers receive null

// Cleanup
sub.unsubscribe(); // CRITICAL: Prevents memory leaks!
```

**Key Features:**
- Observers receive the **current value immediately** when subscribing
- Observers are notified **synchronously** when values change
- Type-safe with `Class<T>` parameter
- Thread-safe for concurrent access

### 3. EventBus - Command & Event Channel

An `EventBus` is for **actions and commands** (things that happen), not state.

```java
EventBus bus = Flow.get().bus("commands");

// Define a command/event
class SaveDocumentCommand {
    public final String filename;
    public SaveDocumentCommand(String filename) {
        this.filename = filename;
    }
}

// Subscribe to commands
bus.on(SaveDocumentCommand.class, cmd -> {
    System.out.println("Saving: " + cmd.filename);
    // Handle the command...
});

// Post a command
bus.post(new SaveDocumentCommand("document.txt"));

// Unsubscribe
bus.off(SaveDocumentCommand.class, listener);
```

**When to Use EventBus vs Store:**
- **Store**: For **state** (data) - things that have a current value
- **EventBus**: For **commands/actions** - things that happen once

### 4. Subscription - Lifecycle Management

Every `observe()` call returns a `Subscription`. **You must unsubscribe** to prevent memory leaks.

```java
public class MyPanel extends JPanel {
    private final List<Subscription> subscriptions = new ArrayList<>();
    
    public MyPanel() {
        Store store = Flow.get().store("data");
        
        Subscription sub = store.observe("key", String.class, value -> {
            // Update UI...
        });
        
        subscriptions.add(sub);
    }
    
    // Call this when disposing the panel
    public void cleanup() {
        subscriptions.forEach(Subscription::unsubscribe);
        subscriptions.clear();
    }
}
```

---

## 📁 Project Structure

```
com.roelias.flowx/
├── Flow.java                    # Main entry point (singleton)
│
├── api/                         # Public interfaces
│   ├── Store.java              # State container interface
│   ├── EventBus.java           # Event bus interface
│   └── Subscription.java       # Lifecycle management interface
│
└── core/                        # Internal implementations
    ├── FlowImpl.java           # Flow singleton implementation
    ├── StoreImpl.java          # Thread-safe Store implementation
    └── EventBusImpl.java       # Thread-safe EventBus implementation
```

**Package Convention:**
- `Flow.java` - Root level, main entry point
- `api/` - Public interfaces (your code imports these)
- `core/` - Implementation details (internal, don't import directly)

---

## 💡 Complete Examples

### Example 1: Basic UI Synchronization (Swing)

```java
import com.roelias.flowx.Flow;
import com.roelias.flowx.api.*;
import javax.swing.*;

public class BasicExample {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("FlowX Basic Example");
            frame.setLayout(new java.awt.BorderLayout());
            
            // Panel A: Text editor
            EditorPanel editor = new EditorPanel();
            
            // Panel B: Display (no reference to Panel A!)
            DisplayPanel display = new DisplayPanel();
            
            frame.add(editor, java.awt.BorderLayout.NORTH);
            frame.add(display, java.awt.BorderLayout.CENTER);
            
            frame.setSize(600, 300);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
            
            // Cleanup on close
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                public void windowClosing(java.awt.event.WindowEvent e) {
                    editor.cleanup();
                    display.cleanup();
                    Flow.get().clearAll();
                }
            });
        });
    }
    
    // Panel A: Updates state when user types
    static class EditorPanel extends JPanel {
        private final Store store = Flow.get().store("document");
        
        public EditorPanel() {
            JTextArea textArea = new JTextArea(5, 40);
            textArea.setBorder(BorderFactory.createTitledBorder("Editor (Type here)"));
            
            // Update state on every keystroke
            textArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
                
                private void update() {
                    store.set("text", textArea.getText());
                }
            });
            
            add(new JScrollPane(textArea));
        }
        
        public void cleanup() {
            // No subscriptions to clean in this panel
        }
    }
    
    // Panel B: Observes state and updates automatically
    static class DisplayPanel extends JPanel {
        private final JLabel label = new JLabel("Waiting for text...");
        private Subscription subscription;
        
        public DisplayPanel() {
            setBorder(BorderFactory.createTitledBorder("Display (Auto-updates)"));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            add(label);
            
            Store store = Flow.get().store("document");
            
            // Observe text changes
            subscription = store.observe("text", String.class, text -> {
                SwingUtilities.invokeLater(() -> {
                    label.setText(text != null && !text.isEmpty() ? text : "Waiting for text...");
                });
            });
        }
        
        public void cleanup() {
            if (subscription != null) {
                subscription.unsubscribe(); // CRITICAL!
            }
        }
    }
}
```

### Example 2: Async Operations with Commands

```java
import com.roelias.flowx.Flow;
import com.roelias.flowx.api.*;
import javax.swing.*;
import java.util.concurrent.*;

public class AsyncExample {
    
    // Command: Request to start processing
    static class StartProcessingCommand {
        public final String data;
        public StartProcessingCommand(String data) { this.data = data; }
    }
    
    // Background service that handles commands
    static class BackgroundService {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private final Store store = Flow.get().store("processing");
        private final EventBus bus = Flow.get().bus("commands");
        
        public void initialize() {
            // Listen for commands
            bus.on(StartProcessingCommand.class, cmd -> {
                // 1. Immediately update state to "RUNNING"
                store.set("status", "RUNNING");
                store.set("progress", 0);
                
                // 2. Execute heavy work on background thread
                executor.submit(() -> {
                    try {
                        // Simulate heavy processing
                        for (int i = 0; i <= 100; i += 10) {
                            Thread.sleep(300);
                            
                            // Update progress
                            final int progress = i;
                            store.set("progress", progress);
                        }
                        
                        // 3. Update state to "DONE"
                        store.set("status", "DONE");
                        store.set("result", "Processed: " + cmd.data);
                        
                    } catch (InterruptedException e) {
                        store.set("status", "ERROR");
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
        
        public void shutdown() {
            executor.shutdown();
        }
    }
    
    // UI Panel that sends commands and observes state
    static class ProcessingPanel extends JPanel {
        private final List<Subscription> subscriptions = new ArrayList<>();
        private final JButton startButton = new JButton("Start Processing");
        private final JProgressBar progressBar = new JProgressBar(0, 100);
        private final JLabel statusLabel = new JLabel("Status: Ready");
        
        public ProcessingPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createTitledBorder("Async Processing"));
            
            progressBar.setStringPainted(true);
            
            Store store = Flow.get().store("processing");
            EventBus bus = Flow.get().bus("commands");
            
            // Button sends command (doesn't know HOW to process)
            startButton.addActionListener(e -> {
                bus.post(new StartProcessingCommand("My Data"));
            });
            
            // Observe status
            Subscription sub1 = store.observe("status", String.class, status -> {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Status: " + status);
                    startButton.setEnabled(!"RUNNING".equals(status));
                });
            });
            
            // Observe progress
            Subscription sub2 = store.observe("progress", Integer.class, progress -> {
                SwingUtilities.invokeLater(() -> {
                    progressBar.setValue(progress != null ? progress : 0);
                });
            });
            
            // Observe result
            Subscription sub3 = store.observe("result", String.class, result -> {
                SwingUtilities.invokeLater(() -> {
                    if (result != null) {
                        JOptionPane.showMessageDialog(this, result);
                    }
                });
            });
            
            subscriptions.add(sub1);
            subscriptions.add(sub2);
            subscriptions.add(sub3);
            
            add(startButton);
            add(Box.createVerticalStrut(10));
            add(statusLabel);
            add(progressBar);
        }
        
        public void cleanup() {
            subscriptions.forEach(Subscription::unsubscribe);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("FlowX Async Example");
            
            // Initialize background service
            BackgroundService service = new BackgroundService();
            service.initialize();
            
            ProcessingPanel panel = new ProcessingPanel();
            frame.add(panel);
            
            frame.setSize(400, 200);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
            
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                public void windowClosing(java.awt.event.WindowEvent e) {
                    panel.cleanup();
                    service.shutdown();
                    Flow.get().clearAll();
                }
            });
        });
    }
}
```

### Example 3: Complete API Usage

This example demonstrates **every method** in the FlowX API:

```java
import com.roelias.flowx.Flow;
import com.roelias.flowx.api.*;
import java.util.*;

public class CompleteAPIExample {
    
    public static void main(String[] args) {
        demonstrateStoreAPI();
        demonstrateEventBusAPI();
        demonstrateFlowAPI();
    }
    
    // ========== STORE API ==========
    static void demonstrateStoreAPI() {
        System.out.println("=== Store API Demo ===\n");
        
        // Get a Store instance
        Store store = Flow.get().store("demo-store");
        
        // 1. set(key, value) - Set a value
        System.out.println("1. Setting values...");
        store.set("name", "Alice");
        store.set("age", 30);
        store.set("active", true);
        
        // 2. get(key, type) - Get a value (type-safe)
        System.out.println("2. Getting values...");
        String name = store.get("name", String.class);
        Integer age = store.get("age", Integer.class);
        System.out.println("Name: " + name + ", Age: " + age);
        
        // 3. getOrDefault(key, type, defaultValue) - Get with fallback
        System.out.println("3. Getting with default...");
        String email = store.getOrDefault("email", String.class, "no-email@example.com");
        System.out.println("Email: " + email); // Returns default
        
        // 4. observe(key, type, listener) - React to changes
        System.out.println("4. Observing changes...");
        List<String> notifications = new ArrayList<>();
        
        Subscription sub = store.observe("name", String.class, newName -> {
            notifications.add("Name changed to: " + newName);
        });
        
        // Observer receives current value immediately
        System.out.println("Initial notification: " + notifications.get(0));
        
        // Update triggers observer
        store.set("name", "Bob");
        System.out.println("After update: " + notifications.get(1));
        
        // 5. remove(key) - Remove a key
        System.out.println("5. Removing key...");
        store.remove("age");
        Integer removedAge = store.get("age", Integer.class);
        System.out.println("Age after removal: " + removedAge); // null
        
        // 6. clear() - Clear all data
        System.out.println("6. Clearing store...");
        store.clear();
        String clearedName = store.get("name", String.class);
        System.out.println("Name after clear: " + clearedName); // null
        
        // 7. unsubscribe() - Stop receiving updates
        sub.unsubscribe();
        store.set("name", "Charlie"); // Won't trigger observer
        System.out.println("Total notifications: " + notifications.size()); // Still 2
        
        System.out.println();
    }
    
    // ========== EVENTBUS API ==========
    static void demonstrateEventBusAPI() {
        System.out.println("=== EventBus API Demo ===\n");
        
        // Get an EventBus instance
        EventBus bus = Flow.get().bus("demo-bus");
        
        // Define event classes
        class UserLoggedIn {
            public final String username;
            UserLoggedIn(String username) { this.username = username; }
        }
        
        class DataSaved {
            public final int recordCount;
            DataSaved(int recordCount) { this.recordCount = recordCount; }
        }
        
        // 1. on(eventType, listener) - Subscribe to events
        System.out.println("1. Subscribing to events...");
        List<String> events = new ArrayList<>();
        
        java.util.function.Consumer<UserLoggedIn> loginListener = event -> {
            events.add("User logged in: " + event.username);
        };
        
        bus.on(UserLoggedIn.class, loginListener);
        
        bus.on(DataSaved.class, event -> {
            events.add("Data saved: " + event.recordCount + " records");
        });
        
        // 2. post(event) - Publish an event
        System.out.println("2. Publishing events...");
        bus.post(new UserLoggedIn("Alice"));
        bus.post(new DataSaved(42));
        
        System.out.println("Event 1: " + events.get(0));
        System.out.println("Event 2: " + events.get(1));
        
        // 3. off(eventType, listener) - Unsubscribe
        System.out.println("3. Unsubscribing...");
        bus.off(UserLoggedIn.class, loginListener);
        
        bus.post(new UserLoggedIn("Bob")); // Won't be received
        System.out.println("Total events after unsubscribe: " + events.size()); // Still 2
        
        // 4. clear() - Remove all listeners
        System.out.println("4. Clearing all listeners...");
        bus.clear();
        
        bus.post(new DataSaved(100)); // No one listening
        System.out.println("Events remain unchanged: " + events.size()); // Still 2
        
        System.out.println();
    }
    
    // ========== FLOW API ==========
    static void demonstrateFlowAPI() {
        System.out.println("=== Flow API Demo ===\n");
        
        // 1. get() - Get singleton instance
        System.out.println("1. Getting Flow singleton...");
        Flow flow = Flow.get();
        Flow flow2 = Flow.get();
        System.out.println("Same instance: " + (flow == flow2)); // true
        
        // 2. store(name) - Get/create Store
        System.out.println("2. Getting Stores...");
        Store store1 = flow.store("my-store");
        Store store2 = flow.store("my-store"); // Same instance
        System.out.println("Same Store instance: " + (store1 == store2)); // true
        
        store1.set("shared", "data");
        String data = store2.get("shared", String.class);
        System.out.println("Shared data: " + data); // "data"
        
        // 3. bus(name) - Get/create EventBus
        System.out.println("3. Getting EventBuses...");
        EventBus bus1 = flow.bus("my-bus");
        EventBus bus2 = flow.bus("my-bus"); // Same instance
        System.out.println("Same EventBus instance: " + (bus1 == bus2)); // true
        
        // 4. clearStore(name) - Clear specific Store
        System.out.println("4. Clearing specific Store...");
        store1.set("test", "value");
        flow.clearStore("my-store");
        
        Store newStore = flow.store("my-store"); // New instance after clear
        String cleared = newStore.get("test", String.class);
        System.out.println("Value after clearStore: " + cleared); // null
        
        // 5. clearBus(name) - Clear specific EventBus
        System.out.println("5. Clearing specific EventBus...");
        final int[] counter = {0};
        bus1.on(String.class, s -> counter[0]++);
        bus1.post("test");
        System.out.println("Events received before clear: " + counter[0]); // 1
        
        flow.clearBus("my-bus");
        EventBus newBus = flow.bus("my-bus");
        newBus.post("test2");
        System.out.println("Events received after clear: " + counter[0]); // Still 1
        
        // 6. clearAll() - Clear everything
        System.out.println("6. Clearing everything...");
        flow.store("temp").set("data", "test");
        flow.bus("temp").on(String.class, s -> {});
        
        flow.clearAll();
        
        Store tempStore = flow.store("temp");
        String tempData = tempStore.get("data", String.class);
        System.out.println("Data after clearAll: " + tempData); // null
        
        System.out.println("\n=== All API methods demonstrated! ===");
    }
}
```

---

## 📖 API Reference

### Flow

Main entry point - singleton gateway to FlowX.

| Method | Description | Example |
|--------|-------------|---------|
| `static Flow get()` | Get singleton instance | `Flow flow = Flow.get();` |
| `Store store(String name)` | Get/create a Store | `Store s = flow.store("users");` |
| `EventBus bus(String name)` | Get/create an EventBus | `EventBus b = flow.bus("events");` |
| `void clearStore(String name)` | Clear & remove Store | `flow.clearStore("users");` |
| `void clearBus(String name)` | Clear & remove EventBus | `flow.clearBus("events");` |
| `void clearAll()` | Clear all Stores & Buses | `flow.clearAll();` |

### Store

Reactive state container (key-value map).

| Method | Description | Returns | Example |
|--------|-------------|---------|---------|
| `<T> void set(String key, T value)` | Set a value, notify observers | void | `store.set("count", 10);` |
| `<T> T get(String key, Class<T> type)` | Get value (non-reactive) | T or null | `String s = store.get("name", String.class);` |
| `<T> T getOrDefault(key, type, defaultValue)` | Get value with fallback | T | `int n = store.getOrDefault("count", Integer.class, 0);` |
| `<T> Subscription observe(key, type, listener)` | Observe changes (reactive) | Subscription | `Subscription sub = store.observe("name", String.class, name -> {...});` |
| `void remove(String key)` | Remove key, notify with null | void | `store.remove("temp");` |
| `void clear()` | Remove all keys & observers | void | `store.clear();` |

**Notes:**
- `observe()` triggers `listener` **immediately** with current value (if exists)
- `observe()` triggers `listener` on every `set()` call for that key
- Type mismatch throws `ClassCastException`

### EventBus

Publish-subscribe event bus for commands.

| Method | Description | Example |
|--------|-------------|---------|
| `<T> void post(T event)` | Publish event to all subscribers | `bus.post(new SaveCommand());` |
| `<T> void on(Class<T> type, Consumer<T> listener)` | Subscribe to event type | `bus.on(SaveCommand.class, cmd -> {...});` |
| `<T> void off(Class<T> type, Consumer<T> listener)` | Unsubscribe specific listener | `bus.off(SaveCommand.class, myListener);` |
| `void clear()` | Remove all listeners | `bus.clear();` |

**Notes:**
- Listeners are called **synchronously** in posting thread
- Events are type-safe - only listeners for exact class are notified

### Subscription

Lifecycle management for Store observers.

| Method | Description | Example |
|--------|-------------|---------|
| `void unsubscribe()` | Cancel subscription, stop receiving updates | `subscription.unsubscribe();` |

**Critical:** Always call `unsubscribe()` to prevent memory leaks!

---

## ⚡ Best Practices

### 1. Always Unsubscribe

```java
public class MyComponent {
    private final List<Subscription> subs = new ArrayList<>();
    
    public MyComponent() {
        Store store = Flow.get().store("data");
        
        // Keep track of subscriptions
        subs.add(store.observe("key1", String.class, this::handleKey1));
        subs.add(store.observe("key2", Integer.class, this::handleKey2));
    }
    
    // Call when component is destroyed/closed
    public void dispose() {
        subs.forEach(Subscription::unsubscribe);
        subs.clear();
    }
}
```

### 2. Use Descriptive Names

```java
// ❌ Bad
Flow.get().store("s1");
Flow.get().bus("b");

// ✅ Good
Flow.get().store("user-session");
Flow.get().store("shopping-cart");
Flow.get().bus("network-events");
Flow.get().bus("ui-commands");
```

### 3. Separate Stores by Domain

```java
// ❌ Bad: Everything in one Store
Store store = Flow.get().store("app");
store.set("userName", "Alice");
store.set("cartTotal", 99.99);
store.set("weatherTemp", 72);

// ✅ Good: Separate concerns
Flow.get().store("user").set("name", "Alice");
Flow.get().store("shopping").set("cartTotal", 99.99);
Flow.get().store("weather").set("temperature", 72);
```

### 4. Update UI on Correct Thread

```java
// ❌ WRONG: May throw exception
store.observe("data", String.class, data -> {
    label.setText(data); // Not on EDT!
});

// ✅ Correct for Swing
store.observe("data", String.class, data -> {
    SwingUtilities.invokeLater(() -> {
        label.setText(data);
    });
});

// ✅ Correct for JavaFX
store.observe("data", String.class, data -> {
    Platform.runLater(() -> {
        label.setText(data);
    });
});
```

### 5. Choose Store vs EventBus Wisely

```java
// ✅ Use Store for STATE (has current value)
store.set("username", "Alice");        // State
store.set("isLoggedIn", true);         // State
store.set("shoppingCartItems", items); // State

// ✅ Use EventBus for COMMANDS (happens once)
bus.post(new SaveDocumentCommand());   // Action
bus.post(new PrintCommand());          // Action
bus.post(new RefreshDataCommand());    // Action
```

---

## 🔒 Thread Safety

FlowX is **100% thread-safe**:

- ✅ All `Store` operations are thread-safe
- ✅ All `EventBus` operations are thread-safe
- ✅ Uses `ConcurrentHashMap` for data storage
- ✅ Uses `CopyOnWriteArrayList` for observers/listeners
- ✅ Safe to call from any thread (EDT, JavaFX thread, background threads)

**Important:** Listeners execute in the **same thread** that called `set()` or `post()`:

```java
// Background thread
new Thread(() -> {
    store.set("data", "value");
    // Observers execute HERE, in this background thread!
}).start();

// UI thread
SwingUtilities.invokeLater(() -> {
    store.set("count", 10);
    // Observers execute HERE, in EDT!
});
```

**Your responsibility:** If an observer needs to update UI, wrap it in `invokeLater()` or `runLater()`.

---

## 🧪 Testing

### Basic Test

```java
import org.junit.*;
import static org.junit.Assert.*;

public class FlowXTest {
    
    @Before
    public void setUp() {
        Flow.get().clearAll(); // Clean slate
    }
    
    @After
    public void tearDown() {
        Flow.get().clearAll(); // Cleanup
    }
    
    @Test
    public void testStoreReactivity() {
        Store store = Flow.get().store("test");
        
        List<String> received = new ArrayList<>();
        
        Subscription sub = store.observe("name", String.class, name -> {
            received.add(name);
        });
        
        store.set("name", "Alice");
        store.set("name", "Bob");
        
        assertEquals(2, received.size());
        assertEquals("Alice", received.get(0));
        assertEquals("Bob", received.get(1));
        
        sub.unsubscribe();
    }
    
    @Test
    public void testUnsubscribe() {
        Store store = Flow.get().store("test");
        
        int[] count = {0};
        Subscription sub = store.observe("value", Integer.class, v -> count[0]++);
        
        store.set("value", 1); // count = 1
        sub.unsubscribe();
        store.set("value", 2); // count still = 1 (not notified)
        
        assertEquals(1, count[0]);
    }
    
    @Test
    public void testEventBus() {
        EventBus bus = Flow.get().bus("test");
        
        List<String> events = new ArrayList<>();
        bus.on(String.class, events::add);
        
        bus.post("Event1");
        bus.post("Event2");
        
        assertEquals(2, events.size());
        assertEquals("Event1", events.get(0));
    }
}
```

### Testing Async Operations

```java
@Test
public void testAsyncFlow() throws Exception {
    Store store = Flow.get().store("async");
    EventBus bus = Flow.get().bus("commands");
    
    CountDownLatch latch = new CountDownLatch(1);
    List<String> states = new ArrayList<>();
    
    // Service that handles commands
    bus.on(ProcessCommand.class, cmd -> {
        store.set("status", "RUNNING");
        
        // Simulate async work
        new Thread(() -> {
            try {
                Thread.sleep(100);
                store.set("status", "DONE");
                latch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    });
    
    // Observer
    store.observe("status", String.class, status -> {
        if (status != null) states.add(status);
    });
    
    // Post command
    bus.post(new ProcessCommand());
    
    // Wait for completion
    assertTrue(latch.await(1, TimeUnit.SECONDS));
    
    assertEquals(2, states.size());
    assertEquals("RUNNING", states.get(0));
    assertEquals("DONE", states.get(1));
}
```

---

## 🎯 Common Patterns

### Pattern 1: Loading State

```java
public class DataLoader {
    private final Store store = Flow.get().store("data");
    private final EventBus bus = Flow.get().bus("commands");
    
    public void initialize() {
        bus.on(LoadDataCommand.class, cmd -> {
            // Set loading state
            store.set("isLoading", true);
            store.set("error", null);
            
            // Load data asynchronously
            CompletableFuture.supplyAsync(() -> {
                return fetchDataFromAPI();
            }).thenAccept(data -> {
                store.set("data", data);
                store.set("isLoading", false);
            }).exceptionally(ex -> {
                store.set("error", ex.getMessage());
                store.set("isLoading", false);
                return null;
            });
        });
    }
}

// UI observes loading state
public class DataPanel extends JPanel {
    public DataPanel() {
        Store store = Flow.get().store("data");
        
        JButton loadBtn = new JButton("Load");
        JLabel statusLabel = new JLabel();
        
        store.observe("isLoading", Boolean.class, loading -> {
            SwingUtilities.invokeLater(() -> {
                loadBtn.setEnabled(!Boolean.TRUE.equals(loading));
                statusLabel.setText(Boolean.TRUE.equals(loading) ? "Loading..." : "Ready");
            });
        });
    }
}
```

### Pattern 2: Form Validation

```java
public class FormValidator {
    private final Store store = Flow.get().store("form");
    
    public void validateEmail(String email) {
        boolean valid = email != null && email.contains("@");
        store.set("emailValid", valid);
        store.set("emailError", valid ? null : "Invalid email");
    }
    
    public void validatePassword(String password) {
        boolean valid = password != null && password.length() >= 8;
        store.set("passwordValid", valid);
        store.set("passwordError", valid ? null : "Password too short");
    }
    
    public void updateFormValid() {
        Boolean emailValid = store.get("emailValid", Boolean.class);
        Boolean passwordValid = store.get("passwordValid", Boolean.class);
        
        boolean formValid = Boolean.TRUE.equals(emailValid) && 
                           Boolean.TRUE.equals(passwordValid);
        
        store.set("formValid", formValid);
    }
}

// UI reacts to validation state
public class FormPanel extends JPanel {
    public FormPanel() {
        Store store = Flow.get().store("form");
        FormValidator validator = new FormValidator();
        
        JTextField emailField = new JTextField(20);
        JLabel emailError = new JLabel();
        JButton submitButton = new JButton("Submit");
        
        // Validate on change
        emailField.addActionListener(e -> {
            validator.validateEmail(emailField.getText());
            validator.updateFormValid();
        });
        
        // Show validation errors
        store.observe("emailError", String.class, error -> {
            SwingUtilities.invokeLater(() -> {
                emailError.setText(error != null ? error : "");
                emailError.setVisible(error != null);
            });
        });
        
        // Enable/disable submit based on form validity
        store.observe("formValid", Boolean.class, valid -> {
            SwingUtilities.invokeLater(() -> {
                submitButton.setEnabled(Boolean.TRUE.equals(valid));
            });
        });
    }
}
```

### Pattern 3: Multi-Component Sync

```java
// Multiple components stay in sync automatically
public class DocumentEditor {
    private final Store store = Flow.get().store("document");
    
    // Editor panel
    class EditorPane extends JTextArea {
        public EditorPane() {
            getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { sync(); }
                public void removeUpdate(DocumentEvent e) { sync(); }
                public void changedUpdate(DocumentEvent e) { sync(); }
                
                private void sync() {
                    store.set("content", getText());
                    store.set("wordCount", getText().split("\\s+").length);
                    store.set("charCount", getText().length());
                }
            });
        }
    }
    
    // Word count display
    class WordCountLabel extends JLabel {
        private Subscription sub;
        
        public WordCountLabel() {
            sub = store.observe("wordCount", Integer.class, count -> {
                SwingUtilities.invokeLater(() -> 
                    setText("Words: " + (count != null ? count : 0)));
            });
        }
        
        public void dispose() { sub.unsubscribe(); }
    }
    
    // Character count display
    class CharCountLabel extends JLabel {
        private Subscription sub;
        
        public CharCountLabel() {
            sub = store.observe("charCount", Integer.class, count -> {
                SwingUtilities.invokeLater(() -> 
                    setText("Chars: " + (count != null ? count : 0)));
            });
        }
        
        public void dispose() { sub.unsubscribe(); }
    }
    
    // Preview pane
    class PreviewPane extends JEditorPane {
        private Subscription sub;
        
        public PreviewPane() {
            setEditable(false);
            sub = store.observe("content", String.class, content -> {
                SwingUtilities.invokeLater(() -> 
                    setText(content != null ? content : ""));
            });
        }
        
        public void dispose() { sub.unsubscribe(); }
    }
    
    // All components automatically stay in sync!
}
```

---

## 🚨 Common Mistakes

### ❌ Mistake 1: Forgetting to Unsubscribe

```java
// ❌ MEMORY LEAK!
public class BadPanel extends JPanel {
    public BadPanel() {
        Store store = Flow.get().store("data");
        
        // Subscription is never cleaned up
        store.observe("key", String.class, value -> {
            label.setText(value);
        });
    }
    // When panel is closed, it's never garbage collected!
}

// ✅ Correct
public class GoodPanel extends JPanel {
    private Subscription sub;
    
    public GoodPanel() {
        Store store = Flow.get().store("data");
        sub = store.observe("key", String.class, value -> {
            label.setText(value);
        });
    }
    
    public void dispose() {
        sub.unsubscribe(); // Prevent memory leak
    }
}
```

### ❌ Mistake 2: Wrong Thread for UI Updates

```java
// ❌ May crash!
new Thread(() -> {
    store.set("data", fetchData());
}).start();

store.observe("data", String.class, data -> {
    label.setText(data); // ERROR: Not on EDT!
});

// ✅ Correct
store.observe("data", String.class, data -> {
    SwingUtilities.invokeLater(() -> {
        label.setText(data); // Safe: On EDT
    });
});
```

### ❌ Mistake 3: Type Mismatch

```java
// ❌ ClassCastException!
store.set("age", 25); // Integer
String age = store.get("age", String.class); // Wrong type!

// ✅ Correct
Integer age = store.get("age", Integer.class);
```

### ❌ Mistake 4: Using Store for Commands

```java
// ❌ Don't use Store for one-time actions
store.set("save-command", true); // Bad! Not state

// ✅ Use EventBus for commands
bus.post(new SaveCommand()); // Good! It's an action
```

---

## 📚 Comparison with Other Patterns

### FlowX vs Traditional Approach

| Aspect | Traditional | FlowX |
|--------|-------------|-------|
| **Coupling** | Tight (direct references) | Zero (via Store/EventBus) |
| **Testability** | Hard (need mock everything) | Easy (test in isolation) |
| **Maintainability** | Poor (changes ripple) | Excellent (localized changes) |
| **Boilerplate** | High (getters, setters, listeners) | Low (just observe) |
| **Thread Safety** | Manual (error-prone) | Built-in (automatic) |

### FlowX vs Observer Pattern

| Aspect | Observer Pattern | FlowX |
|--------|-----------------|-------|
| **Setup** | Manual registration | Automatic via `observe()` |
| **Type Safety** | Weak (Object casting) | Strong (generics) |
| **Memory Leaks** | Common (forget to unregister) | Prevented (Subscription API) |
| **Threading** | Manual synchronization | Built-in thread safety |
| **Initial Value** | No | Yes (immediate notification) |

---

## 🏆 Advanced Topics

### Custom Event Types

```java
// Create rich event types with data
public class UserEvent {
    public enum Type { LOGIN, LOGOUT, UPDATE }
    
    public final Type type;
    public final String username;
    public final long timestamp;
    
    public UserEvent(Type type, String username) {
        this.type = type;
        this.username = username;
        this.timestamp = System.currentTimeMillis();
    }
}

// Usage
EventBus bus = Flow.get().bus("user-events");

bus.on(UserEvent.class, event -> {
    switch (event.type) {
        case LOGIN:
            System.out.println(event.username + " logged in");
            break;
        case LOGOUT:
            System.out.println(event.username + " logged out");
            break;
    }
});

bus.post(new UserEvent(UserEvent.Type.LOGIN, "Alice"));
```

### Computed State

```java
// Automatically compute derived state
public class ShoppingCart {
    private final Store store = Flow.get().store("cart");
    
    public void addItem(CartItem item) {
        List<CartItem> items = store.getOrDefault("items", List.class, new ArrayList<>());
        List<CartItem> updated = new ArrayList<>(items);
        updated.add(item);
        
        store.set("items", updated);
        updateTotals(updated);
    }
    
    private void updateTotals(List<CartItem> items) {
        double subtotal = items.stream()
            .mapToDouble(CartItem::getPrice)
            .sum();
        
        double tax = subtotal * 0.08;
        double total = subtotal + tax;
        
        store.set("subtotal", subtotal);
        store.set("tax", tax);
        store.set("total", total);
        store.set("itemCount", items.size());
    }
}

// UI components observe the computed values
store.observe("total", Double.class, total -> {
    totalLabel.setText(String.format("$%.2f", total));
});
```

### Middleware Pattern

```java
// Log all state changes
public class StateLogger {
    public static void install(String storeName) {
        Store store = Flow.get().store(storeName);
        
        // Intercept all changes by observing with wildcards
        // (Note: This is a simplified example - you'd need to track all keys)
        
        // In a real implementation, you might wrap StoreImpl
        // to add logging before/after each set() call
    }
}
```

---

## 📄 License

MIT License - See [LICENSE](LICENSE) file for details.

---
## 📊 When to Use FlowX

### ✅ Perfect For:
- Desktop applications (Swing, JavaFX)
- Complex UIs with many interconnected components
- Applications with async operations
- Projects that need to scale and be maintainable
- Teams that value clean architecture

### ❌ Not Recommended For:
- Simple apps with 1-2 screens (overkill)
- Web backends (use Spring events instead)
- Android apps (use ViewModel/LiveData instead)
- Applications that don't need state management

---

## 🎓 Learning Path

1. **Start Here:** Read "Quick Start" and "Core Concepts"
2. **Try It:** Run "Example 1: Basic UI Synchronization"
3. **Go Deeper:** Understand "Example 2: Async Operations"
4. **Master It:** Study "Example 3: Complete API Usage"
5. **Apply It:** Build something with FlowX in your project
6. **Optimize:** Read "Best Practices" and "Common Mistakes"

---

**FlowX** - Build decoupled, maintainable Java applications with reactive state management. 🚀

Made with ❤️ by the FlowX Team